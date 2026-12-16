package com.gooservis.andestral.Services.Proyectos;

import com.gooservis.andestral.Componentes.Eventos;
import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.DAO.Proyectos.SeguimientoDataSet;
import com.gooservis.andestral.DAO.Proyectos.TareaDataSet;
import com.gooservis.andestral.Models.Proyectos.Entrega;
import com.gooservis.andestral.Models.Proyectos.Mensaje;
import com.gooservis.andestral.Models.Proyectos.Tarea;
import com.gooservis.andestral.Parameters.Proyectos.SeguimientoParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeguimientoServiceImpl implements SeguimientoService {
    private static final Set<String> ESTADOS = Set.of("PorHacer", "EnCurso", "EnRevision", "Hecha");
    private final SeguimientoDataSet datos;
    private final TareaDataSet tareas;
    private final Predeterminados predeterminados;
    private final Eventos eventos;
    private final com.gooservis.andestral.DAO.Proyectos.ProyectoDataSet proyectos;
    private final com.gooservis.andestral.Services.Conector.OrdenesService ordenes;

    public SeguimientoServiceImpl(SeguimientoDataSet datos, TareaDataSet tareas, Predeterminados predeterminados, Eventos eventos,
            com.gooservis.andestral.DAO.Proyectos.ProyectoDataSet proyectos, com.gooservis.andestral.Services.Conector.OrdenesService ordenes) {
        this.proyectos = proyectos;
        this.ordenes = ordenes;
        this.datos = datos;
        this.tareas = tareas;
        this.predeterminados = predeterminados;
        this.eventos = eventos;
    }

    @Override
    @Transactional
    public Tarea cambiarEstado(ContextoAutenticacion contexto, SeguimientoParameters p) {
        Tarea tarea = exigir(contexto, p);
        if (!ESTADOS.contains(Texto.limpio(p.getEstadoTarea()))) throw new IllegalArgumentException("El estado no es válido.");
        datos.cambiarEstadoTarea(contexto.empresaId(), tarea.getTareaId(), p.getEstadoTarea(), contexto.usuarioUuid());
        datos.agregarNota(contexto.empresaId(), tarea.getTareaId(), null, "movió la tarea a " + nombreEstado(p.getEstadoTarea()), true, contexto.usuarioUuid());
        return devolver(contexto, tarea.getTareaId());
    }

    @Override
    @Transactional
    public Tarea agregarPaso(ContextoAutenticacion contexto, SeguimientoParameters p) {
        Tarea tarea = exigir(contexto, p);
        if (Texto.limpio(p.getTexto()).isEmpty()) throw new IllegalArgumentException("Escribe el paso.");
        datos.agregarPaso(contexto.empresaId(), tarea.getTareaId(), p.getTexto().trim(), contexto.usuarioUuid());
        return devolver(contexto, tarea.getTareaId());
    }

    @Override
    @Transactional
    public Tarea marcarPaso(ContextoAutenticacion contexto, SeguimientoParameters p) {
        Tarea tarea = exigir(contexto, p);
        var paso = tarea.getPasos().stream().filter(x -> x.getPasoId().equals(p.getPasoId())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El paso no existe."));
        boolean hecho = Boolean.TRUE.equals(p.getHecho());
        datos.marcarPaso(contexto.empresaId(), paso.getPasoId(), hecho, contexto.usuarioUuid());
        datos.agregarNota(contexto.empresaId(), tarea.getTareaId(), null, (hecho ? "completó" : "reabrió") + " \"" + paso.getTexto() + "\"", true, contexto.usuarioUuid());
        return devolver(contexto, tarea.getTareaId());
    }

    @Override
    @Transactional
    public Tarea anotar(ContextoAutenticacion contexto, SeguimientoParameters p) {
        Tarea tarea = exigir(contexto, p);
        if (Texto.limpio(p.getTexto()).isEmpty()) throw new IllegalArgumentException("Escribe tu intervención.");
        datos.agregarNota(contexto.empresaId(), tarea.getTareaId(), null, p.getTexto().trim(), Boolean.TRUE.equals(p.getHecho()), contexto.usuarioUuid());
        return devolver(contexto, tarea.getTareaId());
    }

    @Override
    public List<Mensaje> mensajes(ContextoAutenticacion contexto, SeguimientoParameters p) {
        Long proyectoId = p == null ? null : p.getProyectoId();
        predeterminados.exigir("proyecto", proyectoId, contexto.empresaId());
        return datos.mensajes(contexto.empresaId(), proyectoId);
    }

    @Override
    public List<Mensaje> enviar(ContextoAutenticacion contexto, SeguimientoParameters p) {
        Long proyectoId = p == null ? null : p.getProyectoId();
        predeterminados.exigir("proyecto", proyectoId, contexto.empresaId());
        String texto = Texto.limpio(p.getTexto());
        if (texto.isEmpty() || texto.length() > 8000) throw new IllegalArgumentException("Escribe un mensaje.");
        datos.agregarMensaje(contexto.empresaId(), proyectoId, null, texto, null, contexto.usuarioUuid());
        eventos.cambio(contexto.empresaId(), "mensajes");
        return datos.mensajes(contexto.empresaId(), proyectoId);
    }

    @Override
    public List<Entrega> entregas(ContextoAutenticacion contexto) {
        return datos.entregas(contexto.empresaId());
    }

    @Override
    @Transactional
    public Entrega resolver(ContextoAutenticacion contexto, SeguimientoParameters p) {
        Entrega entrega = p == null || p.getEntregaId() == null ? null : datos.entrega(contexto.empresaId(), p.getEntregaId());
        if (entrega == null) throw new IllegalArgumentException("La entrega no existe.");
        if (!"EnRevision".equals(entrega.getEstadoEntrega())) throw new IllegalArgumentException("La entrega no está esperando revisión.");
        boolean integrar = Boolean.TRUE.equals(p.getIntegrar());
        String motivo = Texto.limpio(p.getMotivo());
        if (!integrar && motivo.isEmpty()) throw new IllegalArgumentException("Explica qué hay que cambiar.");
        if (integrar) {
            var proyecto = proyectos.findById(contexto.empresaId(), entrega.getProyectoId());
            ordenes.ejecutar(contexto.empresaId(), proyecto.getEstacionId(), "integrar", java.util.Map.of("proyectoId", proyecto.getProyectoId(),
                    "proyecto", proyecto.getNombre(), "tareaId", entrega.getTareaId(), "rama", entrega.getRama()), 120);
        }
        entrega.setEstadoEntrega(integrar ? "Integrada" : "Devuelta");
        entrega.setMotivo(motivo);
        datos.actualizarEntrega(contexto.empresaId(), entrega, contexto.usuarioUuid());
        datos.cambiarEstadoTarea(contexto.empresaId(), entrega.getTareaId(), integrar ? "Hecha" : "EnCurso", contexto.usuarioUuid());
        datos.agregarNota(contexto.empresaId(), entrega.getTareaId(), null, integrar ? "integró la entrega de la rama " + entrega.getRama() : "devolvió la entrega: " + motivo, true, contexto.usuarioUuid());
        eventos.cambio(contexto.empresaId(), "proyectos");
        return datos.entrega(contexto.empresaId(), entrega.getEntregaId());
    }

    private Tarea exigir(ContextoAutenticacion contexto, SeguimientoParameters p) {
        Tarea tarea = p == null || p.getTareaId() == null ? null : tareas.findById(contexto.empresaId(), p.getTareaId());
        if (tarea == null) throw new IllegalArgumentException("La tarea no existe.");
        return tarea;
    }

    private Tarea devolver(ContextoAutenticacion contexto, Long tareaId) {
        eventos.cambio(contexto.empresaId(), "proyectos");
        return tareas.findById(contexto.empresaId(), tareaId);
    }

    private String nombreEstado(String estado) {
        return switch (estado) {
            case "PorHacer" -> "Por hacer";
            case "EnCurso" -> "En curso";
            case "EnRevision" -> "En revisión";
            default -> "Hecha";
        };
    }
}
