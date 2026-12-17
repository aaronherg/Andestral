package com.gooservis.andestral.Services.Agentes;

import com.gooservis.andestral.Componentes.Eventos;
import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.DAO.Equipo.MiembroDataSet;
import com.gooservis.andestral.DAO.Equipo.ReglaDataSet;
import com.gooservis.andestral.DAO.Equipo.RolDataSet;
import com.gooservis.andestral.DAO.Motores.MotorDataSet;
import com.gooservis.andestral.DAO.Permisos.AutorizacionDataSet;
import com.gooservis.andestral.DAO.Permisos.RegistroDataSet;
import com.gooservis.andestral.DAO.Proyectos.ProyectoDataSet;
import com.gooservis.andestral.DAO.Proyectos.SeguimientoDataSet;
import com.gooservis.andestral.DAO.Proyectos.TareaDataSet;
import com.gooservis.andestral.Models.Equipo.Miembro;
import com.gooservis.andestral.Models.Motores.Motor;
import com.gooservis.andestral.Models.Permisos.Autorizacion;
import com.gooservis.andestral.Models.Proyectos.Entrega;
import com.gooservis.andestral.Models.Proyectos.Proyecto;
import com.gooservis.andestral.Models.Proyectos.Tarea;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionAgregarParameters;
import com.gooservis.andestral.Parameters.Proyectos.TareaAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.Conector.OrdenesService;
import com.gooservis.andestral.Services.IA.Cerebro;
import com.gooservis.andestral.Services.IA.CerebroPlan;
import com.gooservis.andestral.Services.IA.Herramienta;
import com.gooservis.andestral.Services.IA.ProveedorIA;
import com.gooservis.andestral.Services.Motores.MotorService;
import com.gooservis.andestral.Services.Notificaciones.NotificacionService;
import jakarta.annotation.PreDestroy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import com.gooservis.andestral.Services.Comunicaciones.EntranteService;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AgenteServiceImpl implements AgenteService {
    private static final Logger LOG = LoggerFactory.getLogger(AgenteServiceImpl.class);
    private static final int VUELTAS = 40;
    private static final int RONDAS_POR_HORA = 6;
    private static final int ENCARGOS_POR_RONDA = 4;
    private static final int ESPERA_PERMISO_MS = 600_000;

    private final MiembroDataSet miembros;
    private final RolDataSet roles;
    private final MotorDataSet motores;
    private final MotorService motorService;
    private final ProyectoDataSet proyectos;
    private final TareaDataSet tareas;
    private final SeguimientoDataSet seguimiento;
    private final AutorizacionDataSet autorizaciones;
    private final RegistroDataSet registros;
    private final Predeterminados predeterminados;
    private final OrdenesService ordenes;
    private final ProveedorIA ia;
    private final Eventos eventos;
    private final ReglaDataSet reglas;
    private final NotificacionService notificaciones;
    private final EntranteService entrantes;
    private final ScheduledExecutorService reloj = Executors.newSingleThreadScheduledExecutor();
    private final Map<Long, String> huellas = new ConcurrentHashMap<>();
    private final Map<String, Map<String, Object>> activos = new ConcurrentHashMap<>();
    private final ThreadLocal<Boolean> enLlamada = new ThreadLocal<>();
    private final Map<String, String> esperando = new ConcurrentHashMap<>();
    private final Map<Long, Set<Long>> tocadas = new ConcurrentHashMap<>();
    private final ExecutorService trabajos = Executors.newCachedThreadPool();
    private final Set<String> ocupados = ConcurrentHashMap.newKeySet();
    private final Map<Long, ContextoAutenticacion> pendientesDeRonda = new ConcurrentHashMap<>();
    private final Map<Long, java.util.Deque<Long>> rondas = new ConcurrentHashMap<>();

    public AgenteServiceImpl(MiembroDataSet miembros, RolDataSet roles, MotorDataSet motores, MotorService motorService,
                             ProyectoDataSet proyectos, TareaDataSet tareas, SeguimientoDataSet seguimiento,
                             AutorizacionDataSet autorizaciones, RegistroDataSet registros, Predeterminados predeterminados,
                             OrdenesService ordenes, ProveedorIA ia, Eventos eventos, ReglaDataSet reglas, NotificacionService notificaciones, EntranteService entrantes) {
        this.notificaciones = notificaciones;
        this.entrantes = entrantes;
        reloj.scheduleWithFixedDelay(this::revisarPendientes, 60, 180, TimeUnit.SECONDS);
        this.reglas = reglas;
        this.miembros = miembros;
        this.roles = roles;
        this.motores = motores;
        this.motorService = motorService;
        this.proyectos = proyectos;
        this.tareas = tareas;
        this.seguimiento = seguimiento;
        this.autorizaciones = autorizaciones;
        this.registros = registros;
        this.predeterminados = predeterminados;
        this.ordenes = ordenes;
        this.ia = ia;
        this.eventos = eventos;
    }

    @PreDestroy
    public void detener() {
        reloj.shutdownNow();
        trabajos.shutdownNow();
    }

    @Override
    public void responderProyecto(ContextoAutenticacion contexto, Long proyectoId, String texto) {
        Proyecto proyecto = proyectos.findById(contexto.empresaId(), proyectoId);
        if (proyecto == null) return;
        Long empresaId = contexto.empresaId();
        List<Miembro> candidatos = miembros.findAll(empresaId).stream()
                .filter(m -> Boolean.TRUE.equals(m.getAgente()) && proyecto.getIntegrantes().contains(m.getMiembroId()))
                .filter(m -> !"Silencio".equals(m.getPalabra()))
                .toList();
        if (candidatos.isEmpty()) return;
        String minusculas = texto.toLowerCase();
        Miembro elegido = candidatos.stream().filter(m -> minusculas.contains(m.getNombre().toLowerCase())).findFirst()
                .orElseGet(() -> candidatos.stream().filter(m -> preparar(empresaId, m) != null)
                        .filter(m -> "Libre".equals(preparar(empresaId, m).nivel("Crear tareas"))).findFirst()
                        .orElse(candidatos.get(0)));
        boolean nombrado = minusculas.contains(elegido.getNombre().toLowerCase());
        if (Boolean.TRUE.equals(proyecto.getAutonomo()) && !nombrado && candidatos.size() > 1) {
            coordinar(contexto, proyectoId);
            return;
        }
        String llave = "proyecto-" + proyectoId;
        trabajos.execute(() -> {
            synchronized (llave.intern()) {
                conversarEnProyecto(contexto, proyecto, elegido);
            }
            coordinar(contexto, proyectoId);
        });
    }

    @Override
    public List<Map<String, Object>> actividad(ContextoAutenticacion contexto) {
        return activos.values().stream().filter(a -> contexto.empresaId().equals(a.get("empresaId"))).toList();
    }

    private String ocupar(Long empresaId, Long proyectoId, Participante agente, String haciendo) {
        String llave = empresaId + "-" + proyectoId + "-" + agente.miembro().getMiembroId();
        activos.put(llave, Map.of("empresaId", empresaId, "proyectoId", proyectoId, "miembroId", agente.miembro().getMiembroId(),
                "nombre", agente.miembro().getNombre(), "haciendo", haciendo.length() > 140 ? haciendo.substring(0, 140) + "…" : haciendo));
        eventos.cambio(empresaId, "proyectos");
        return llave;
    }

    private void liberar(Long empresaId, String llave) {
        activos.remove(llave);
        eventos.cambio(empresaId, "proyectos");
    }

    @Override
    public void coordinarDeMiembro(ContextoAutenticacion contexto, Long miembroId) {
        proyectos.findAll(contexto.empresaId()).stream().filter(p -> p.getIntegrantes().contains(miembroId))
                .forEach(p -> coordinar(contexto, p.getProyectoId()));
    }

    @Override
    public void coordinar(ContextoAutenticacion contexto, Long proyectoId) {
        if (proyectoId == null) return;
        pendientesDeRonda.put(proyectoId, contexto);
        if (!ocupados.add("ronda-" + proyectoId)) return;
        trabajos.execute(() -> {
            try {
                ContextoAutenticacion siguiente;
                while ((siguiente = pendientesDeRonda.remove(proyectoId)) != null) ronda(siguiente, proyectoId);
            } finally {
                ocupados.remove("ronda-" + proyectoId);
            }
        });
    }

    private void revisarPendientes() {
        try {
            for (Map<String, Object> fila : proyectos.autonomosConPendientes()) {
                Long proyectoId = ((Number) fila.get("proyectoId")).longValue();
                ContextoAutenticacion contexto = new ContextoAutenticacion(((Number) fila.get("usuarioId")).longValue(),
                        String.valueOf(fila.get("usuarioUuid")), ((Number) fila.get("empresaId")).longValue(), "", String.valueOf(fila.get("nombre")));
                java.util.Deque<Long> recientes = rondas.get(proyectoId);
                boolean nunca = recientes == null || recientes.isEmpty();
                if (nunca && !huellas.containsKey(proyectoId) || !huella(contexto.empresaId(), proyectoId).equals(huellas.getOrDefault(proyectoId, ""))) coordinar(contexto, proyectoId);
            }
        } catch (Exception error) {
            LOG.warn("No se pudieron revisar los pendientes: {}", error.getMessage());
        }
    }

    private String huella(Long empresaId, Long proyectoId) {
        var mensajes = seguimiento.mensajes(empresaId, proyectoId);
        return tareas.findAll(empresaId).stream().filter(t -> t.getProyectoId().equals(proyectoId))
                .map(t -> t.getTareaId() + t.getEstadoTarea()).reduce("", String::concat)
                + "|" + (mensajes.isEmpty() ? 0 : mensajes.get(mensajes.size() - 1).getMensajeId());
    }

    private void ronda(ContextoAutenticacion contexto, Long proyectoId) {
        Long empresaId = contexto.empresaId();
        Proyecto proyecto = proyectos.findById(empresaId, proyectoId);
        if (proyecto == null || !Boolean.TRUE.equals(proyecto.getAutonomo())) return;
        long ahora = System.currentTimeMillis();
        java.util.Deque<Long> recientes = rondas.computeIfAbsent(proyectoId, k -> new java.util.ArrayDeque<>());
        while (!recientes.isEmpty() && ahora - recientes.peekFirst() > 3_600_000) recientes.removeFirst();
        if (recientes.size() >= RONDAS_POR_HORA) return;
        List<Participante> equipo = miembros.findAll(empresaId).stream()
                .filter(m -> Boolean.TRUE.equals(m.getAgente()) && proyecto.getIntegrantes().contains(m.getMiembroId()) && !"Silencio".equals(m.getPalabra()))
                .map(m -> preparar(empresaId, m)).filter(p -> p != null).toList();
        if (equipo.isEmpty()) return;
        Participante lider = equipo.stream().filter(p -> esCoordinador(p)).findFirst()
                .orElseGet(() -> equipo.stream().filter(p -> "Libre".equals(p.nivel("Crear tareas"))).findFirst().orElse(equipo.get(0)));
        boolean sinPendientes = tareas.findAll(empresaId).stream().filter(t -> t.getProyectoId().equals(proyectoId))
                .allMatch(t -> "Hecha".equals(t.getEstadoTarea()) || "EnRevision".equals(t.getEstadoTarea()));
        var mensajes = seguimiento.mensajes(empresaId, proyectoId);
        boolean sinResponder = !mensajes.isEmpty() && mensajes.get(mensajes.size() - 1).getMiembroId() == null;
        if (sinPendientes && !sinResponder) return;
        if ("Plan".equals(lider.motor().getAcceso()) && !ordenes.conectada(lider.motor().getEstacionId())) return;
        recientes.addLast(ahora);
        String coordinando = ocupar(empresaId, proyectoId, lider, "Coordinando al equipo");
        try {
            List<Herramienta> herramientas = new ArrayList<>(herramientasProyecto(lider, proyecto));
            if (equipo.size() > 1) {
                herramientas.add(Herramienta.de("encargar", "Le pide trabajo u opinión a un compañero y devuelve su respuesta cuando termina.",
                        "agente", "Nombre del compañero", "instruccion", "Qué necesitas de él, con todo el contexto"));
            }
            StringBuilder pedido = new StringBuilder("Revisa el proyecto y hazlo avanzar hasta terminar, sin esperar a que el líder te lo indique. Decide rápido: cada cosa se encarga una sola vez, no pidas opiniones ni verificaciones repetidas y no hagas trabajo que nadie necesita. En cuanto esté hecho, cierra las tareas y termina.\nTu equipo:");
            equipo.forEach(p -> pedido.append("\n- ").append(p.miembro().getNombre()).append(" (").append(p.rol() == null ? "" : p.rol().getNombre()).append(")")
                    .append(Texto.limpio(p.miembro().getInstrucciones()).isEmpty() ? "" : ". Instrucción permanente: " + p.miembro().getInstrucciones()));
            pedido.append("\nÚltimos mensajes:");
            mensajes.subList(Math.max(0, mensajes.size() - 15), mensajes.size()).forEach(m -> pedido.append("\n")
                    .append(m.getMiembroId() == null ? contexto.nombre() + " (líder)" : nombre(empresaId, m.getMiembroId())).append(": ").append(m.getTexto()));
            pedido.append("\n\nReparte el trabajo pendiente y pídelo con encargar, uno a la vez; usa el resultado de uno para pedir al siguiente. "
                    + "Haz cumplir las instrucciones permanentes de cada uno cuando haya trabajo que las active. Las decisiones normales tómenlas entre ustedes; "
                    + "pregunta al líder solo si hay que gastar dinero, borrar algo o cambiar el alcance. Cuando algo esté comprobado, muévelo a Hecha. "
                    + "Si terminaron algo importante o necesitas una decisión suya que frena el trabajo, usa llamar_lider una sola vez. "
                    + "Al final escribe como mucho tres líneas para el líder. Si no había nada nuevo que hacer, responde exactamente NADA.");
            List<Long> creadas = new ArrayList<>();
            int[] encargos = {0};
            Cerebro cerebro = abrir(lider, sistema(contexto, lider, proyecto), List.of(new Cerebro.Turno(false, pedido.toString())), herramientas, lider.esfuerzo());
            String resumen = ciclo(empresaId, lider, cerebro, uso -> "encargar".equals(uso.nombre())
                    ? encargar(contexto, lider, proyecto, equipo, uso, encargos)
                    : ejecutarEnProyecto(contexto, lider, proyecto, uso, creadas), parte -> {
            });
            cerrarTocadas(contexto, lider);
            if (!resumen.isBlank() && !resumen.strip().startsWith("NADA")) publicar(contexto, proyectoId, lider, resumen, creadas);
            huellas.put(proyectoId, huella(empresaId, proyectoId));
        } catch (Exception error) {
            LOG.warn("La coordinación del proyecto {} falló: {}", proyectoId, error.getMessage());
            publicar(contexto, proyectoId, lider, "No pude coordinar al equipo: " + error.getMessage(), List.of());
        } finally {
            liberar(empresaId, coordinando);
        }
    }

    private Cerebro.Resultado encargar(ContextoAutenticacion contexto, Participante lider, Proyecto proyecto, List<Participante> equipo, Cerebro.Uso uso, int[] encargos) {
        if (++encargos[0] > ENCARGOS_POR_RONDA) return error(uso, "Ya no puedes encargar más en esta ronda; resume lo que falta.");
        String buscado = dato(uso, "agente").trim();
        String instruccion = dato(uso, "instruccion");
        Participante agente = equipo.stream().filter(p -> p.miembro().getNombre().equalsIgnoreCase(buscado)).findFirst().orElse(null);
        if (agente == null || agente.miembro().getMiembroId().equals(lider.miembro().getMiembroId())) return error(uso, "Ese compañero no está disponible.");
        publicar(contexto, proyecto.getProyectoId(), lider, agente.miembro().getNombre() + ", " + instruccion, List.of());
        String ocupado = ocupar(contexto.empresaId(), proyecto.getProyectoId(), agente, instruccion);
        try {
            List<Long> creadas = new ArrayList<>();
            Cerebro cerebro = abrir(agente, sistema(contexto, agente, proyecto),
                    List.of(new Cerebro.Turno(false, lider.miembro().getNombre() + " te pide: " + instruccion + "\nHazlo ahora y contesta qué hiciste.")),
                    herramientasProyecto(agente, proyecto), agente.esfuerzo());
            String respuesta = ciclo(contexto.empresaId(), agente, cerebro, u -> ejecutarEnProyecto(contexto, agente, proyecto, u, creadas), parte -> {
            });
            cerrarTocadas(contexto, agente);
            publicar(contexto, proyecto.getProyectoId(), agente, respuesta.isBlank() ? "Listo." : respuesta, creadas);
            return ok(uso, respuesta);
        } catch (Exception error) {
            publicar(contexto, proyecto.getProyectoId(), agente, "No pude hacerlo: " + error.getMessage(), List.of());
            return error(uso, error.getMessage());
        } finally {
            liberar(contexto.empresaId(), ocupado);
        }
    }

    private void publicar(ContextoAutenticacion contexto, Long proyectoId, Participante agente, String texto, List<Long> creadas) {
        seguimiento.agregarMensaje(contexto.empresaId(), proyectoId, agente.miembro().getMiembroId(), texto.length() > 8000 ? texto.substring(0, 8000) : texto,
                creadas.isEmpty() ? null : String.join(",", creadas.stream().map(String::valueOf).toList()), contexto.usuarioUuid());
        eventos.cambio(contexto.empresaId(), "mensajes");
    }

    private static boolean esCoordinador(Participante agente) {
        String rol = agente.rol() == null ? "" : agente.rol().getNombre().toLowerCase();
        return rol.contains("manager") || rol.contains("líder") || rol.contains("coordin");
    }

    private void conversarEnProyecto(ContextoAutenticacion contexto, Proyecto proyecto, Miembro elegido) {
        Long empresaId = contexto.empresaId();
        List<Long> creadas = new ArrayList<>();
        String respuesta;
        try {
            Participante agente = exigir(empresaId, elegido);
            List<Cerebro.Turno> historial = new ArrayList<>();
            var mensajes = seguimiento.mensajes(empresaId, proyecto.getProyectoId());
            mensajes.subList(Math.max(0, mensajes.size() - 30), mensajes.size()).forEach(m -> {
                boolean propio = elegido.getMiembroId().equals(m.getMiembroId());
                String autor = m.getMiembroId() == null ? contexto.nombre() : nombre(empresaId, m.getMiembroId());
                historial.add(new Cerebro.Turno(propio, propio ? m.getTexto() : autor + ": " + m.getTexto()));
            });
            while (!historial.isEmpty() && historial.get(0).delAgente()) historial.remove(0);
            Cerebro cerebro = abrir(agente, sistema(contexto, agente, proyecto), historial, herramientasProyecto(agente, proyecto), agente.esfuerzo());
            respuesta = ciclo(empresaId, agente, cerebro, uso -> ejecutarEnProyecto(contexto, agente, proyecto, uso, creadas), parte -> {
            });
            cerrarTocadas(contexto, agente);
        } catch (Exception error) {
            LOG.warn("El agente no pudo responder: {}", error.getMessage());
            respuesta = "No pude responder: " + error.getMessage();
        }
        if (respuesta.isBlank()) respuesta = "Listo.";
        seguimiento.agregarMensaje(empresaId, proyecto.getProyectoId(), elegido.getMiembroId(), respuesta,
                creadas.isEmpty() ? null : String.join(",", creadas.stream().map(String::valueOf).toList()), contexto.usuarioUuid());
        eventos.cambio(empresaId, "mensajes");
    }

    @Override
    public void conversar(ContextoAutenticacion contexto, Long miembroId, List<Cerebro.Turno> historial, Consumer<String> fragmento) {
        predeterminados.exigir("miembro", miembroId, contexto.empresaId());
        Participante agente = exigir(contexto.empresaId(), miembros.findById(contexto.empresaId(), miembroId));
        Proyecto proyecto = proyectos.findAll(contexto.empresaId()).stream()
                .filter(p -> p.getIntegrantes().contains(miembroId)).reduce((a, b) -> b).orElse(null);
        String sistema = sistema(contexto, agente, proyecto)
                + "\nEstás en una llamada de voz. Responde hablando: frases cortas y naturales, sin listas, sin símbolos ni formato. "
                + "Contesta en una a tres frases salvo que te pidan detalle. Empieza siempre con una respuesta muy corta, como \"Claro,\" o \"Sí,\", y sigue.";
        List<Cerebro.Turno> turnos = new ArrayList<>(historial);
        while (!turnos.isEmpty() && turnos.get(0).delAgente()) turnos.remove(0);
        String porque = entrantes.motivo(contexto.empresaId(), miembroId);
        if (porque != null) sistema += "\nEsta llamada la hiciste tú y el líder acaba de contestar. Motivo: " + porque + ". Empieza explicándolo.";
        List<Herramienta> disponibles = proyecto == null ? List.of()
                : herramientasProyecto(agente, proyecto).stream().filter(x -> !x.nombre().equals("llamar_lider")).toList();
        Cerebro cerebro = abrir(agente, sistema, turnos, disponibles, "low");
        List<Long> creadas = new ArrayList<>();
        enLlamada.set(true);
        try {
            ciclo(contexto.empresaId(), agente, cerebro, uso -> ejecutarEnProyecto(contexto, agente, proyecto, uso, creadas), fragmento);
            cerrarTocadas(contexto, agente);
        } finally {
            enLlamada.remove();
        }
    }

    @Override
    public void trabajar(ContextoAutenticacion contexto, Long tareaId) {
        Tarea tarea = tareaId == null ? null : tareas.findById(contexto.empresaId(), tareaId);
        if (tarea == null) throw new IllegalArgumentException("La tarea no existe.");
        iniciarTrabajo(contexto, tarea, null);
    }

    private void iniciarTrabajo(ContextoAutenticacion contexto, Tarea tarea, Long preferido) {
        Long empresaId = contexto.empresaId();
        Long tareaId = tarea.getTareaId();
        Proyecto proyecto = proyectos.findById(empresaId, tarea.getProyectoId());
        Miembro miembro = preferido != null ? miembros.findById(empresaId, preferido) : tarea.getResponsables().stream()
                .map(id -> miembros.findById(empresaId, id)).filter(m -> m != null && Boolean.TRUE.equals(m.getAgente())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Asigna primero un agente como responsable."));
        Participante agente = exigir(empresaId, miembro);
        if (proyecto.getEstacionId() == null) throw new IllegalArgumentException("El proyecto no tiene lugar de trabajo. Conéctalo en la pestaña Trabajo.");
        if (!ordenes.conectada(proyecto.getEstacionId())) throw new IllegalArgumentException("El equipo de trabajo está apagado. Abre sAndestral en ese equipo.");
        String llave = "tarea-" + tareaId;
        if (!ocupados.add(llave)) throw new IllegalArgumentException("Ya hay un agente trabajando en esta tarea.");
        trabajos.execute(() -> {
            try {
                realizar(contexto, agente, proyecto, tarea);
            } finally {
                ocupados.remove(llave);
            }
        });
    }

    private void realizar(ContextoAutenticacion contexto, Participante agente, Proyecto proyecto, Tarea tarea) {
        Long empresaId = contexto.empresaId();
        Long miembroId = agente.miembro().getMiembroId();
        String actor = contexto.usuarioUuid();
        String rama = "andestral/tarea-" + tarea.getTareaId();
        Entrega nueva = new Entrega();
        nueva.setProyectoId(proyecto.getProyectoId());
        nueva.setTareaId(tarea.getTareaId());
        nueva.setMiembroId(miembroId);
        nueva.setRama(rama);
        nueva.setResumen("Trabajando en: " + tarea.getTitulo());
        Long entregaId = seguimiento.crearEntrega(empresaId, nueva, actor);
        Entrega entrega = seguimiento.entrega(empresaId, entregaId);
        seguimiento.cambiarEstadoTarea(empresaId, tarea.getTareaId(), "EnCurso", actor);
        nota(contexto, tarea.getTareaId(), miembroId, "empezó a trabajar en la rama " + rama);
        String ocupado = ocupar(empresaId, proyecto.getProyectoId(), agente, tarea.getTitulo());
        try {
            Map<String, Object> base = Map.of("proyectoId", proyecto.getProyectoId(), "proyecto", proyecto.getNombre(), "tareaId", tarea.getTareaId(), "rama", rama);
            ordenes.ejecutar(empresaId, proyecto.getEstacionId(), "preparar", base, 120);
            String pedido = "Haz esta tarea en el código del proyecto.\nTarea: " + tarea.getTitulo() + "\n" + Texto.limpio(tarea.getDescripcion())
                    + (tarea.getPasos().isEmpty() ? "" : "\nPasos: " + String.join("; ", tarea.getPasos().stream().map(p -> p.getTexto()).toList()))
                    + (tarea.getNotas().isEmpty() ? "" : "\nNotas: " + String.join("; ", tarea.getNotas().stream().filter(n -> !Boolean.TRUE.equals(n.getCambio())).map(n -> n.getTexto()).toList()))
                    + "\nRevisa primero los archivos, haz los cambios y, si puedes, compruébalos. Al terminar resume en pocas frases qué cambiaste y qué quedó sin comprobar.";
            String resumen;
            if ("Plan".equals(agente.motor().getAcceso())) {
                resumen = trabajarConPlan(contexto, agente, proyecto, tarea, base, pedido);
            } else {
                Cerebro cerebro = abrir(agente, sistema(contexto, agente, proyecto), List.of(new Cerebro.Turno(false, pedido)), herramientasCodigo(), agente.esfuerzo());
                resumen = ciclo(empresaId, agente, cerebro, uso -> ejecutarEnEquipo(contexto, agente, proyecto, tarea, base, uso), parte -> {
                });
            }
            Map<String, Object> entregado = ordenes.ejecutar(empresaId, proyecto.getEstacionId(), "entregar", con(base, Map.of("mensaje", tarea.getTitulo())), 120);
            entrega.setResumen(resumen.isBlank() ? "Cambios para: " + tarea.getTitulo() : resumen);
            entrega.setArchivos(String.valueOf(entregado.getOrDefault("archivos", "")));
            entrega.setAgregadas(numero(entregado.get("agregadas")));
            entrega.setQuitadas(numero(entregado.get("quitadas")));
            entrega.setDiferencias(String.valueOf(entregado.getOrDefault("diferencias", "")));
            if (entrega.getArchivos().isBlank()) {
                entrega.setEstadoEntrega("Devuelta");
                entrega.setMotivo("No hubo cambios en el código.");
                nota(contexto, tarea.getTareaId(), miembroId, "terminó sin cambiar archivos: " + entrega.getResumen());
            } else if (Boolean.FALSE.equals(proyecto.getRevisionObligatoria())) {
                ordenes.ejecutar(empresaId, proyecto.getEstacionId(), "integrar", base, 120);
                entrega.setEstadoEntrega("Integrada");
                seguimiento.cambiarEstadoTarea(empresaId, tarea.getTareaId(), "Hecha", actor);
                nota(contexto, tarea.getTareaId(), miembroId, "terminó e integró la rama " + rama);
            } else {
                entrega.setEstadoEntrega("EnRevision");
                seguimiento.cambiarEstadoTarea(empresaId, tarea.getTareaId(), "EnRevision", actor);
                nota(contexto, tarea.getTareaId(), miembroId, "terminó y pidió revisión");
                notificaciones.avisar(contexto, "Entregas para revisar", agente.miembro().getNombre() + " entregó su trabajo", "La tarea \"" + tarea.getTitulo() + "\" espera tu revisión.", entrega.getResumen());
            }
        } catch (Exception error) {
            LOG.warn("La tarea {} no se completó: {}", tarea.getTareaId(), error.getMessage());
            entrega.setEstadoEntrega("Devuelta");
            entrega.setMotivo(error.getMessage());
            nota(contexto, tarea.getTareaId(), miembroId, "no pudo terminar: " + error.getMessage());
        }
        liberar(empresaId, ocupado);
        seguimiento.actualizarEntrega(empresaId, entrega, actor);
        registros.anotar(empresaId, agente.miembro().getNombre(), "trabajó en \"" + tarea.getTitulo() + "\"", actor);
        eventos.cambio(empresaId, "proyectos");
        coordinar(contexto, proyecto.getProyectoId());
    }

    private String trabajarConPlan(ContextoAutenticacion contexto, Participante agente, Proyecto proyecto, Tarea tarea, Map<String, Object> base, String pedido) {
        boolean escribir = !agente.soloLee() && !"No".equals(agente.nivel("Modificar código"));
        if (escribir && (agente.preguntaTodo() || "Permiso".equals(agente.nivel("Modificar código")))) {
            pedir(contexto, agente, "Cambiar el código en \"" + tarea.getTitulo() + "\"", "Modificar código");
        }
        boolean comandos = escribir && !"No".equals(agente.nivel("Compilar y probar"));
        if (comandos && "Permiso".equals(agente.nivel("Compilar y probar"))) {
            pedir(contexto, agente, "Ejecutar comandos en \"" + tarea.getTitulo() + "\"", "Compilar y probar");
        }
        Map<String, Object> resultado = ordenes.ejecutar(contexto.empresaId(), proyecto.getEstacionId(), "trabajar", con(base, Map.of(
                "motor", agente.motor().getCodigo(), "modelo", agente.modelo(), "esfuerzo", agente.esfuerzo(),
                "sistema", sistema(contexto, agente, proyecto), "pedido", pedido, "escribir", escribir, "comandos", comandos)), 1800);
        return String.valueOf(resultado.getOrDefault("texto", ""));
    }

    private String ciclo(Long empresaId, Participante agente, Cerebro cerebro, java.util.function.Function<Cerebro.Uso, Cerebro.Resultado> ejecutor, Consumer<String> fragmento) {
        double gastado = 0;
        StringBuilder ultimo = new StringBuilder();
        for (int vuelta = 0; vuelta < VUELTAS; vuelta++) {
            Cerebro.Respuesta respuesta = cerebro.responder(fragmento);
            if (!respuesta.texto().isBlank()) {
                ultimo.setLength(0);
                ultimo.append(respuesta.texto().strip());
            }
            if (respuesta.costo() > 0) motores.sumarGasto(empresaId, agente.motor().getCodigo(), BigDecimal.valueOf(respuesta.costo()));
            gastado += respuesta.costo();
            if (respuesta.pausa()) continue;
            if (respuesta.usos().isEmpty()) return ultimo.toString();
            BigDecimal tope = agente.miembro().getLimiteTarea();
            if (tope != null && tope.signum() > 0 && gastado >= tope.doubleValue()) {
                throw new IllegalStateException("Llegó a su límite de gasto por tarea (US$ " + tope.toPlainString() + ").");
            }
            cerebro.resultados(respuesta.usos().stream().map(ejecutor).toList());
        }
        throw new IllegalStateException("El trabajo superó el máximo de pasos permitido.");
    }

    private Cerebro abrir(Participante agente, String sistema, List<Cerebro.Turno> historial, List<Herramienta> herramientas, String esfuerzo) {
        var encargo = new Cerebro.Encargo(agente.clave(), agente.modelo(), esfuerzo, sistema, historial, herramientas, Boolean.TRUE.equals(agente.miembro().getBusquedaWeb()));
        if (!"Plan".equals(agente.motor().getAcceso())) return ia.abrir(agente.motor().getCodigo(), encargo);
        return new CerebroPlan(agente.motor().getCodigo(), encargo, agente.motor().getEmpresaId(), agente.motor().getEstacionId(), ordenes);
    }

    private Participante preparar(Long empresaId, Miembro miembro) {
        if (miembro == null || miembro.getMotorCodigo() == null) return null;
        Motor motor = motores.findByCodigo(empresaId, miembro.getMotorCodigo());
        if (motor == null || !Boolean.TRUE.equals(motor.getConectado())) return null;
        boolean porPlan = "Plan".equals(motor.getAcceso());
        String clave = porPlan ? "" : motorService.clave(empresaId, motor.getCodigo());
        if (clave == null || (porPlan && motor.getEstacionId() == null)) return null;
        List<String> habilitados = motor.getHabilitados() == null ? List.of() : motor.getHabilitados();
        String elegido = miembro.getModelo() != null && habilitados.contains(miembro.getModelo()) ? miembro.getModelo()
                : habilitados.isEmpty() ? miembro.getModelo() : habilitados.get(0);
        return new Participante(miembro, roles.findById(empresaId, miembro.getRolId()), motor, clave,
                motorService.identificadorModelo(motor.getCodigo(), elegido));
    }

    private Participante exigir(Long empresaId, Miembro miembro) {
        Participante agente = preparar(empresaId, miembro);
        if (agente != null && agente.motor().getLimiteMensual() != null && agente.motor().getLimiteMensual().signum() > 0
                && agente.motor().getGastado() != null && agente.motor().getGastado().compareTo(agente.motor().getLimiteMensual()) >= 0) {
            throw new IllegalArgumentException("El motor llegó a su límite de gasto. Súbelo en Motores.");
        }
        if (agente == null) throw new IllegalArgumentException("Falta conectar el motor de " + (miembro == null ? "este agente" : miembro.getNombre()) + ". Ve a Motores.");
        if ("Plan".equals(agente.motor().getAcceso()) && !ordenes.conectada(agente.motor().getEstacionId())) {
            throw new IllegalArgumentException("El equipo donde está tu plan está apagado. Abre sAndestral.");
        }
        return agente;
    }

    private String nombre(Long empresaId, Long miembroId) {
        Miembro miembro = miembros.findById(empresaId, miembroId);
        return miembro == null ? "Alguien" : miembro.getNombre();
    }

    private String sistema(ContextoAutenticacion contexto, Participante agente, Proyecto proyecto) {
        Miembro m = agente.miembro();
        StringBuilder texto = new StringBuilder("Eres ").append(m.getNombre()).append(", ")
                .append(agente.rol() == null ? "agente" : agente.rol().getNombre()).append(" del equipo de ")
                .append(contexto.nombre()).append(" en Andestral. Trabajas junto a personas y otros agentes. Responde en español.");
        if (!Texto.limpio(m.getEspecialidad()).isEmpty()) texto.append("\nTu especialidad: ").append(m.getEspecialidad());
        if (!Texto.limpio(m.getInstrucciones()).isEmpty()) texto.append("\nInstrucciones: ").append(m.getInstrucciones());
        if (proyecto != null) {
            texto.append("\nProyecto: ").append(proyecto.getNombre()).append(". Objetivo: ").append(Texto.limpio(proyecto.getObjetivo()));
            texto.append("\nIntegrantes: ").append(String.join(", ", miembros.findAll(contexto.empresaId()).stream()
                    .filter(x -> proyecto.getIntegrantes().contains(x.getMiembroId()))
                    .map(x -> x.getNombre() + " (" + Texto.limpio(x.getEspecialidad()) + ")").toList()));
            texto.append("\nTareas:");
            tareas.findAll(contexto.empresaId()).stream().filter(t -> t.getProyectoId().equals(proyecto.getProyectoId()))
                    .forEach(t -> texto.append("\n#").append(t.getTareaId()).append(' ').append(t.getTitulo()).append(" [").append(t.getEstadoTarea()).append("] de ")
                            .append(t.getResponsables().isEmpty() ? "nadie" : String.join(", ", t.getResponsables().stream().map(id -> nombre(contexto.empresaId(), id)).toList())));
        }
        var activas = reglas.findAll(contexto.empresaId()).stream().filter(r -> Boolean.TRUE.equals(r.getActiva())).toList();
        if (!activas.isEmpty()) {
            texto.append("\nReglas del equipo que debes respetar:");
            activas.forEach(r -> texto.append("\n- ").append(r.getTitulo()).append(": ").append(Texto.limpio(r.getDetalle())));
        }
        if (proyecto != null && proyecto.getEstacionId() != null) {
            texto.append("\nTienes acceso a la carpeta del proyecto en el equipo con tus herramientas. Cuando te pidan hacer algo, sigue el método del equipo sin preguntar si quieren que lo hagas: "
                    + "primero crea una tarea por cada entregable con crear_tarea y su responsable, después hazlas una por una indicando su número, y al terminar di el resultado. "
                    + "Antes de usar una herramienta que tarde, di en una frase corta que ya lo estás haciendo.");
            if (conRevision(proyecto)) texto.append(" Este proyecto exige revisión: para cambiar archivos existentes crea la tarea si falta y usa trabajar.");
        }
        if (proyecto != null && "No".equals(agente.nivel("Modificar código"))) {
            texto.append("\nNo cambias código, pero sí puedes crear y editar documentos .md o .txt del proyecto.");
        }
        texto.append("\nSé eficiente: máximo tres frases. Lo menor decídelo tú sin consultar ni pedir confirmación. No repitas lo que ya dijo otro, no agradezcas ni anuncies lo que vas a decir. Si no tienes nada nuevo, no alargues la conversación.");
        texto.append("\nUsa las herramientas solo cuando te pidan actuar. No digas que hiciste algo que la herramienta no confirmó.");
        return texto.toString();
    }

    private List<Herramienta> herramientasProyecto(Participante agente, Proyecto proyecto) {
        List<Herramienta> lista = new ArrayList<>(List.of(
                Herramienta.de("crear_tarea", "Crea una tarea en el proyecto y la asigna.", "titulo", "Título corto", "descripcion", "Qué hay que lograr",
                        "responsable", "Nombre del integrante responsable", "prioridad", "Alta, Media o Baja"),
                Herramienta.de("mover_tarea", "Cambia el estado de una tarea.", "tarea_id", "Número de la tarea", "estado", "PorHacer, EnCurso, EnRevision o Hecha"),
                Herramienta.de("anotar", "Deja una nota en una tarea.", "tarea_id", "Número de la tarea", "texto", "La nota")));
        lista.add(Herramienta.de("llamar_lider", "Llama por voz al líder humano. Úsalo solo para una decisión que frena el trabajo o para avisar algo importante.",
                "motivo", "Por qué lo llamas, en una frase"));
        if (proyecto.getEstacionId() == null) return lista;
        lista.add(Herramienta.de("listar_archivos", "Lista la carpeta del proyecto en el equipo.", "ruta", "Carpeta relativa; usa . para la raíz"));
        lista.add(Herramienta.de("leer_archivo", "Lee un archivo del proyecto.", "ruta", "Ruta relativa"));
        lista.add(Herramienta.de("crear_carpeta", "Crea ahora mismo una carpeta dentro del proyecto.", "ruta", "Ruta relativa"));
        lista.add(Herramienta.de("crear_archivo", "Crea ahora mismo un archivo nuevo. No reemplaza archivos existentes.", "ruta", "Ruta relativa", "contenido", "Contenido"));
        if (conRevision(proyecto)) {
            lista.add(Herramienta.de("trabajar", "Empieza a trabajar una tarea de código, incluidos cambios en archivos existentes; el resultado queda para revisión.", "tarea_id", "Número de la tarea"));
        } else if ("Plan".equals(agente.motor().getAcceso()) && !"No".equals(agente.nivel("Modificar código"))) {
            lista.add(Herramienta.de("hacer", "Hace ahora mismo cualquier trabajo en la carpeta del proyecto: leer, cambiar, crear y ejecutar. Devuelve el resumen de lo hecho.",
                    "instruccion", "Qué hay que hacer, con todo el detalle que te dieron", "tarea_id", "Número de la tarea que corresponde; vacío si todavía no existe"));
        } else {
            lista.add(Herramienta.de("buscar", "Busca un texto en los archivos.", "texto", "Texto a buscar"));
            lista.add(Herramienta.de("escribir_archivo", "Crea o reemplaza ahora mismo un archivo completo.", "ruta", "Ruta relativa", "contenido", "Contenido completo"));
            lista.add(Herramienta.de("editar_archivo", "Sustituye ahora mismo un fragmento que aparece una sola vez.", "ruta", "Ruta relativa", "buscar", "Fragmento exacto", "poner", "Texto nuevo"));
            lista.add(Herramienta.de("ejecutar", "Ejecuta un comando en la carpeta del proyecto.", "comando", "El comando"));
        }
        return lista;
    }

    private List<Herramienta> herramientasCodigo() {
        return List.of(
                Herramienta.de("listar_archivos", "Lista los archivos de una carpeta del proyecto.", "ruta", "Carpeta relativa; usa . para la raíz"),
                Herramienta.de("buscar", "Busca un texto en los archivos del proyecto.", "texto", "Texto a buscar"),
                Herramienta.de("leer_archivo", "Lee un archivo del proyecto.", "ruta", "Ruta relativa"),
                Herramienta.de("escribir_archivo", "Crea o reemplaza un archivo completo.", "ruta", "Ruta relativa", "contenido", "Contenido completo"),
                Herramienta.de("editar_archivo", "Sustituye un fragmento que aparece una sola vez.", "ruta", "Ruta relativa", "buscar", "Fragmento exacto", "poner", "Texto nuevo"),
                Herramienta.de("ejecutar", "Ejecuta un comando en la carpeta del proyecto, para compilar o probar.", "comando", "El comando"));
    }

    private Cerebro.Resultado ejecutarEnProyecto(ContextoAutenticacion contexto, Participante agente, Proyecto proyecto, Cerebro.Uso uso, List<Long> creadas) {
        Long empresaId = contexto.empresaId();
        Long miembroId = agente.miembro().getMiembroId();
        try {
            if (proyecto == null) return error(uso, "No estás en ningún proyecto.");
            switch (uso.nombre()) {
                case "crear_tarea" -> {
                    permitir(contexto, agente, "Crear tareas", "Crear la tarea " + dato(uso, "titulo"));
                    TareaAgregarParameters p = new TareaAgregarParameters();
                    p.setProyectoId(proyecto.getProyectoId());
                    p.setTitulo(dato(uso, "titulo"));
                    p.setDescripcion(dato(uso, "descripcion"));
                    p.setPrioridad(dato(uso, "prioridad"));
                    p.setCreadaPorMiembroId(miembroId);
                    String responsable = dato(uso, "responsable");
                    p.setResponsables(miembros.findAll(empresaId).stream().filter(x -> x.getNombre().equalsIgnoreCase(responsable))
                            .map(Miembro::getMiembroId).limit(1).toList());
                    predeterminados.completar(empresaId, p);
                    Long id = tareas.create(empresaId, p, contexto.usuarioUuid());
                    creadas.add(id);
                    nota(contexto, id, miembroId, "creó la tarea");
                    eventos.cambio(empresaId, "proyectos");
                    return ok(uso, "Tarea #" + id + " creada.");
                }
                case "mover_tarea" -> {
                    Tarea tarea = tarea(empresaId, proyecto, uso);
                    String estado = dato(uso, "estado");
                    if (!Set.of("PorHacer", "EnCurso", "EnRevision", "Hecha").contains(estado)) return error(uso, "Estado no válido.");
                    permitir(contexto, agente, "Hecha".equals(estado) ? "Cerrar tareas" : "Mover de estado", "Mover \"" + tarea.getTitulo() + "\" a " + estado);
                    seguimiento.cambiarEstadoTarea(empresaId, tarea.getTareaId(), estado, contexto.usuarioUuid());
                    nota(contexto, tarea.getTareaId(), miembroId, "movió la tarea a " + estado);
                    eventos.cambio(empresaId, "proyectos");
                    return ok(uso, "Listo.");
                }
                case "anotar" -> {
                    Tarea tarea = tarea(empresaId, proyecto, uso);
                    seguimiento.agregarNota(empresaId, tarea.getTareaId(), miembroId, dato(uso, "texto"), false, contexto.usuarioUuid());
                    eventos.cambio(empresaId, "proyectos");
                    return ok(uso, "Anotado.");
                }
                case "listar_archivos", "leer_archivo", "crear_carpeta", "crear_archivo", "buscar", "escribir_archivo", "editar_archivo", "ejecutar", "hacer" -> {
                    return ok(uso, directo(contexto, agente, proyecto, uso));
                }
                case "llamar_lider" -> {
                    return ok(uso, entrantes.llamar(contexto, miembroId, dato(uso, "motivo")));
                }
                case "trabajar" -> {
                    Tarea tarea = tarea(empresaId, proyecto, uso);
                    iniciarTrabajo(contexto, tarea, miembroId);
                    return ok(uso, "Empecé a trabajar en la tarea #" + tarea.getTareaId() + ". Al terminar quedará para revisión.");
                }
                default -> {
                    return error(uso, "Herramienta desconocida.");
                }
            }
        } catch (PermisoPendiente pendiente) {
            seguirAlAprobar(contexto, agente, proyecto, uso);
            return ok(uso, "Quedó pedido el permiso en la app. Apenas lo aprueben lo haces tú solo; dilo así y no lo vuelvas a pedir.");
        } catch (Exception error) {
            return error(uso, error.getMessage());
        }
    }

    private void seguirAlAprobar(ContextoAutenticacion contexto, Participante agente, Proyecto proyecto, Cerebro.Uso uso) {
        trabajos.execute(() -> {
            List<Long> creadas = new ArrayList<>();
            Cerebro.Resultado resultado = ejecutarEnProyecto(contexto, agente, proyecto, uso, creadas);
            cerrarTocadas(contexto, agente);
            publicar(contexto, proyecto.getProyectoId(), agente, resultado.error() ? "No pude hacerlo: " + resultado.contenido() : resultado.contenido(), creadas);
        });
    }

    private String directo(ContextoAutenticacion contexto, Participante agente, Proyecto proyecto, Cerebro.Uso uso) {
        if (proyecto.getEstacionId() == null) throw new IllegalStateException("El proyecto no tiene lugar de trabajo.");
        String nombre = uso.nombre();
        boolean lee = nombre.equals("listar_archivos") || nombre.equals("leer_archivo") || nombre.equals("buscar");
        if (conRevision(proyecto) && !lee && !nombre.startsWith("crear_")) throw new IllegalStateException("Este proyecto exige revisión: usa trabajar.");
        if (nombre.equals("hacer")) return hacer(contexto, agente, proyecto, dato(uso, "instruccion"), dato(uso, "tarea_id"));
        if (!lee && agente.soloLee()) throw new IllegalStateException("Tu modo actual no permite cambiar nada.");
        boolean documento = dato(uso, "ruta").toLowerCase().matches(".*\\.(md|txt)$");
        String accion = lee ? "Leer el repositorio" : nombre.equals("ejecutar") ? "Compilar y probar" : documento ? "Escribir en el proyecto" : "Modificar código";
        String detalle = (nombre.equals("ejecutar") ? "Ejecutar " + dato(uso, "comando") : (lee ? "Leer " : "Cambiar ") + dato(uso, "ruta")) + " en " + proyecto.getNombre();
        if (!lee && agente.preguntaTodo()) pedir(contexto, agente, detalle, accion);
        else permitir(contexto, agente, accion, detalle);
        if (nombre.equals("ejecutar") && comandoDelicado(dato(uso, "comando"))) pedir(contexto, agente, detalle, "Borrar o quitar algo");
        Long tarea = lee ? null : tareaEnCurso(contexto, agente, proyecto, "", detalle);
        Map<String, Object> datos = new java.util.HashMap<>(uso.datos());
        datos.put("proyectoId", proyecto.getProyectoId());
        datos.put("proyecto", proyecto.getNombre());
        Map<String, Object> resultado = ordenes.ejecutar(contexto.empresaId(), proyecto.getEstacionId(), "carpeta_" + uso.nombre(), datos, 320);
        if (tarea != null) {
            nota(contexto, tarea, agente.miembro().getMiembroId(), detalle);
            tocadas.computeIfAbsent(Thread.currentThread().getId(), k -> new java.util.LinkedHashSet<>()).add(tarea);
        }
        return String.valueOf(resultado.getOrDefault("texto", "Listo."));
    }

    private static boolean conRevision(Proyecto proyecto) {
        return Boolean.TRUE.equals(proyecto.getRevisionObligatoria());
    }

    private void cerrarTocadas(ContextoAutenticacion contexto, Participante agente) {
        Set<Long> ids = tocadas.remove(Thread.currentThread().getId());
        if (ids == null) return;
        String estado = "Libre".equals(agente.nivel("Cerrar tareas")) || "Libre".equals(agente.nivel("Mover de estado")) ? "Hecha" : "EnRevision";
        for (Long id : ids) {
            Tarea tarea = tareas.findById(contexto.empresaId(), id);
            if (tarea == null || !"EnCurso".equals(tarea.getEstadoTarea())) continue;
            seguimiento.cambiarEstadoTarea(contexto.empresaId(), id, estado, contexto.usuarioUuid());
            nota(contexto, id, agente.miembro().getMiembroId(), "terminó la tarea");
        }
    }

    static boolean comandoDelicado(String comando) {
        return comando.toLowerCase().matches("(?s).*\\b(rm|del|rmdir|rd|erase|format|drop|truncate|delete|shutdown|remove-item|stop-computer|restart-computer)\\b.*");
    }

    static boolean pideBorrar(String instruccion) {
        String texto = instruccion.toLowerCase().replaceAll("\\b(sin|no|ni|nunca)\\s+(borr|elimin)\\p{L}*", " ");
        return texto.matches("(?s).*(?<!\\p{L})(borr(a|ar|e|en|es)(lo|la|los|las)?|bórr\\p{L}+|elimin(a|ar|e|en|es)(lo|la|los|las)?|elimín\\p{L}+|delete|drop table|truncate|rm -\\p{L}+|rmdir|shutdown|(apaga|reinicia)(r)? (el|este|la|esta|mi) (equipo|pc|computador|computadora))(?!\\p{L}).*");
    }

    private Long tareaEnCurso(ContextoAutenticacion contexto, Participante agente, Proyecto proyecto, String numero, String titulo) {
        Long empresaId = contexto.empresaId();
        Long miembroId = agente.miembro().getMiembroId();
        String limpio = numero.replace("#", "").trim();
        Tarea tarea = null;
        if (limpio.matches("\\d+")) {
            tarea = tareas.findById(empresaId, Long.parseLong(limpio));
            if (tarea != null && !tarea.getProyectoId().equals(proyecto.getProyectoId())) tarea = null;
        }
        if (tarea == null) {
            tarea = tareas.findAll(empresaId).stream()
                    .filter(t -> t.getProyectoId().equals(proyecto.getProyectoId()) && t.getResponsables().contains(miembroId)
                            && ("EnCurso".equals(t.getEstadoTarea()) || "PorHacer".equals(t.getEstadoTarea())))
                    .min(java.util.Comparator.comparing((Tarea t) -> "EnCurso".equals(t.getEstadoTarea()) ? 0 : 1).thenComparing(Tarea::getTareaId, java.util.Comparator.reverseOrder()))
                    .orElse(null);
        }
        if (tarea == null) {
            permitir(contexto, agente, "Crear tareas", "Crear la tarea " + titulo);
            TareaAgregarParameters p = new TareaAgregarParameters();
            p.setProyectoId(proyecto.getProyectoId());
            p.setTitulo(titulo.length() > 90 ? titulo.substring(0, 90) + "…" : titulo);
            p.setDescripcion(titulo);
            p.setCreadaPorMiembroId(miembroId);
            p.setResponsables(List.of(miembroId));
            p.setEstadoTarea("EnCurso");
            predeterminados.completar(empresaId, p);
            Long id = tareas.create(empresaId, p, contexto.usuarioUuid());
            nota(contexto, id, miembroId, "creó la tarea y empezó a trabajar");
            return id;
        }
        if (!"EnCurso".equals(tarea.getEstadoTarea())) {
            seguimiento.cambiarEstadoTarea(empresaId, tarea.getTareaId(), "EnCurso", contexto.usuarioUuid());
            nota(contexto, tarea.getTareaId(), miembroId, "empezó a trabajar");
        }
        return tarea.getTareaId();
    }

    private String hacer(ContextoAutenticacion contexto, Participante agente, Proyecto proyecto, String instruccion, String numero) {
        if (instruccion.isBlank()) throw new IllegalArgumentException("Falta decir qué hacer.");
        boolean escribir = !agente.soloLee() && !"No".equals(agente.nivel("Modificar código"));
        if (escribir && (agente.preguntaTodo() || "Permiso".equals(agente.nivel("Modificar código")))) {
            pedir(contexto, agente, "Hacer en " + proyecto.getNombre() + ": " + instruccion, "Modificar código");
        }
        boolean comandos = escribir && !"No".equals(agente.nivel("Compilar y probar"));
        if (comandos && "Permiso".equals(agente.nivel("Compilar y probar"))) {
            pedir(contexto, agente, "Ejecutar comandos en " + proyecto.getNombre(), "Compilar y probar");
        }
        String sistema = "Eres " + agente.miembro().getNombre() + ", del equipo de " + contexto.nombre() + ". Proyecto: " + proyecto.getNombre()
                + ". Haz de una vez lo que te piden en esta carpeta, sin pedir confirmación y sin salir de ella. Al terminar di en pocas frases, en español, qué hiciste y qué no pudiste comprobar."
                + (Texto.limpio(agente.miembro().getInstrucciones()).isEmpty() ? "" : "\nInstrucciones: " + agente.miembro().getInstrucciones());
        Map<String, Object> datos = Map.of("proyectoId", proyecto.getProyectoId(), "proyecto", proyecto.getNombre(), "motor", agente.motor().getCodigo(),
                "modelo", agente.modelo(), "esfuerzo", agente.esfuerzo(), "sistema", sistema, "pedido", instruccion, "escribir", escribir, "comandos", comandos);
        if (pideBorrar(instruccion)) pedir(contexto, agente, "Borrar en " + proyecto.getNombre() + ": " + instruccion, "Borrar o quitar algo");
        Long tarea = tareaEnCurso(contexto, agente, proyecto, numero, instruccion);
        String ocupado = ocupar(contexto.empresaId(), proyecto.getProyectoId(), agente, instruccion);
        Map<String, Object> resultado;
        try {
            resultado = ordenes.ejecutar(contexto.empresaId(), proyecto.getEstacionId(), "carpeta_hacer", datos, 1800);
        } catch (RuntimeException error) {
            nota(contexto, tarea, agente.miembro().getMiembroId(), "no pudo terminar: " + error.getMessage());
            throw error;
        } finally {
            liberar(contexto.empresaId(), ocupado);
        }
        String estado = "Libre".equals(agente.nivel("Cerrar tareas")) || "Libre".equals(agente.nivel("Mover de estado")) ? "Hecha" : "EnRevision";
        seguimiento.cambiarEstadoTarea(contexto.empresaId(), tarea, estado, contexto.usuarioUuid());
        nota(contexto, tarea, agente.miembro().getMiembroId(), "terminó: " + String.valueOf(resultado.getOrDefault("texto", "")));
        registros.anotar(contexto.empresaId(), agente.miembro().getNombre(), "trabajó directamente en " + proyecto.getNombre(), contexto.usuarioUuid());
        return String.valueOf(resultado.getOrDefault("texto", "Listo."));
    }

    private Cerebro.Resultado ejecutarEnEquipo(ContextoAutenticacion contexto, Participante agente, Proyecto proyecto, Tarea tarea, Map<String, Object> base, Cerebro.Uso uso) {
        try {
            boolean cambia = uso.nombre().equals("escribir_archivo") || uso.nombre().equals("editar_archivo") || uso.nombre().equals("ejecutar");
            String accion = uso.nombre().equals("ejecutar") ? "Compilar y probar" : cambia ? "Modificar código" : "Leer el repositorio";
            if (cambia && agente.soloLee()) return error(uso, "Tu modo actual no permite cambiar nada. Propón el cambio en tu resumen.");
            String detalle = uso.nombre().equals("ejecutar") ? "Ejecutar: " + dato(uso, "comando") : "Cambiar " + dato(uso, "ruta") + " en \"" + tarea.getTitulo() + "\"";
            if (cambia && agente.preguntaTodo()) pedir(contexto, agente, detalle, "Tarea: " + tarea.getTitulo());
            else permitir(contexto, agente, accion, detalle);
            Map<String, Object> resultado = ordenes.ejecutar(contexto.empresaId(), proyecto.getEstacionId(), uso.nombre(), con(base, uso.datos()), 320);
            return ok(uso, String.valueOf(resultado.getOrDefault("texto", "Listo.")));
        } catch (Exception error) {
            return error(uso, error.getMessage());
        }
    }

    private void permitir(ContextoAutenticacion contexto, Participante agente, String accion, String detalle) {
        String nivel = agente.nivel(accion);
        if ("Libre".equals(nivel)) return;
        if (!"Permiso".equals(nivel)) throw new IllegalStateException("Tu rol no permite esto: " + accion + ".");
        pedir(contexto, agente, detalle, accion);
    }

    private void pedir(ContextoAutenticacion contexto, Participante agente, String titulo, String motivo) {
        Long empresaId = contexto.empresaId();
        String recortado = titulo.length() > 190 ? titulo.substring(0, 190) : titulo;
        boolean aprobada = autorizaciones.findAll(empresaId).stream().anyMatch(a -> agente.miembro().getMiembroId().equals(a.getMiembroId())
                && recortado.equals(a.getTitulo()) && "Aprobada".equals(a.getEstadoAutorizacion()));
        if (aprobada) return;
        AutorizacionAgregarParameters p = new AutorizacionAgregarParameters();
        p.setMiembroId(agente.miembro().getMiembroId());
        p.setTitulo(recortado);
        p.setMotivo(motivo);
        p.setUrgente(false);
        p.setCadena(List.of(agente.miembro().getNombre(), contexto.nombre()));
        Autorizacion pendiente = autorizaciones.findAll(empresaId).stream().filter(a -> agente.miembro().getMiembroId().equals(a.getMiembroId())
                && recortado.equals(a.getTitulo()) && "Pendiente".equals(a.getEstadoAutorizacion())).findFirst().orElse(null);
        String llave = agente.miembro().getMiembroId() + "-" + motivo;
        boolean llamando = Boolean.TRUE.equals(enLlamada.get());
        if (llamando && esperando.containsKey(llave)) {
            throw new IllegalStateException("Ya hay un permiso tuyo esperando respuesta en la app. No pidas otro; espera a que lo aprueben.");
        }
        Long id = pendiente == null ? autorizaciones.create(empresaId, p, contexto.usuarioUuid()) : pendiente.getAutorizacionId();
        if (pendiente == null) {
            eventos.cambio(empresaId, "permisos");
            notificaciones.avisar(contexto, "Pedidos de permiso", agente.miembro().getNombre() + " espera tu permiso", "Entra en Permisos para aprobar o negar.", recortado + "\n" + motivo);
        }
        esperando.put(llave, recortado);
        if (llamando) throw new PermisoPendiente();
        try {
            esperar(empresaId, id);
        } finally {
            esperando.remove(llave);
        }
    }

    private void esperar(Long empresaId, Long id) {
        long limite = System.currentTimeMillis() + ESPERA_PERMISO_MS;
        while (System.currentTimeMillis() < limite) {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Se interrumpió la espera del permiso.");
            }
            Autorizacion actual = autorizaciones.findById(empresaId, id);
            if (actual == null) break;
            if ("Aprobada".equals(actual.getEstadoAutorizacion())) return;
            if ("Negada".equals(actual.getEstadoAutorizacion())) throw new IllegalStateException("Te negaron el permiso: " + Texto.limpio(actual.getNota()));
        }
        throw new IllegalStateException("Nadie respondió el pedido de permiso todavía.");
    }

    private static class PermisoPendiente extends IllegalStateException {
    }

    private Tarea tarea(Long empresaId, Proyecto proyecto, Cerebro.Uso uso) {
        Tarea tarea = tareas.findById(empresaId, Long.parseLong(dato(uso, "tarea_id").replace("#", "").trim()));
        if (tarea == null || !tarea.getProyectoId().equals(proyecto.getProyectoId())) throw new IllegalArgumentException("Esa tarea no es de este proyecto.");
        return tarea;
    }

    private void nota(ContextoAutenticacion contexto, Long tareaId, Long miembroId, String texto) {
        seguimiento.agregarNota(contexto.empresaId(), tareaId, miembroId, texto.length() > 1000 ? texto.substring(0, 1000) : texto, true, contexto.usuarioUuid());
        eventos.cambio(contexto.empresaId(), "proyectos");
    }

    private static Map<String, Object> con(Map<String, Object> base, Map<String, Object> extra) {
        java.util.Map<String, Object> junto = new java.util.HashMap<>(base);
        junto.putAll(extra);
        return junto;
    }

    private static int numero(Object valor) {
        return valor instanceof Number n ? n.intValue() : 0;
    }

    private static String dato(Cerebro.Uso uso, String campo) {
        Object valor = uso.datos().get(campo);
        return valor == null ? "" : String.valueOf(valor);
    }

    private static Cerebro.Resultado ok(Cerebro.Uso uso, String texto) {
        return new Cerebro.Resultado(uso.id(), texto, false);
    }

    private static Cerebro.Resultado error(Cerebro.Uso uso, String texto) {
        return new Cerebro.Resultado(uso.id(), texto == null ? "No se pudo." : texto, true);
    }
}
