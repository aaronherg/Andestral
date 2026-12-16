package com.gooservis.andestral.Services.Comunicaciones;

import com.gooservis.andestral.Componentes.Eventos;
import com.gooservis.andestral.DAO.Comunicaciones.ComunicacionDataSet;
import com.gooservis.andestral.DAO.Seguridad.AutenticacionDataSet;
import com.gooservis.andestral.Models.Comunicaciones.Llamada;
import com.gooservis.andestral.Models.Seguridad.Usuario;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import jakarta.annotation.PreDestroy;
import java.time.LocalTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class EntranteServiceImpl implements EntranteService {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final long ENTRE_LLAMADAS_MS = 600_000;
    private static final int TIMBRE_SEGUNDOS = 60;

    private record Aviso(Long miembroId, String motivo, long desde, String actor) {
    }

    private final ComunicacionDataSet datos;
    private final AutenticacionDataSet usuarios;
    private final Eventos eventos;
    private final Map<Long, Aviso> sonando = new ConcurrentHashMap<>();
    private final Map<Long, Aviso> ultimo = new ConcurrentHashMap<>();
    private final ScheduledExecutorService reloj = Executors.newSingleThreadScheduledExecutor();

    public EntranteServiceImpl(ComunicacionDataSet datos, AutenticacionDataSet usuarios, Eventos eventos) {
        this.datos = datos;
        this.usuarios = usuarios;
        this.eventos = eventos;
    }

    @PreDestroy
    public void detener() {
        reloj.shutdownNow();
    }

    @Override
    public String llamar(ContextoAutenticacion contexto, Long miembroId, String motivo) {
        Long empresaId = contexto.empresaId();
        Aviso anterior = ultimo.get(empresaId);
        if (sonando.containsKey(empresaId) || (anterior != null && System.currentTimeMillis() - anterior.desde() < ENTRE_LLAMADAS_MS)) {
            return "Ya se llamó al líder hace poco. Déjale el aviso por escrito.";
        }
        Aviso aviso = new Aviso(miembroId, motivo, System.currentTimeMillis(), contexto.usuarioUuid());
        ultimo.put(empresaId, aviso);
        if (noMolestar(contexto.usuarioId())) {
            perdida(empresaId, aviso);
            return "El líder está en horario de no molestar. Quedó como llamada perdida.";
        }
        sonando.put(empresaId, aviso);
        eventos.cambio(empresaId, "llamada");
        reloj.schedule(() -> {
            if (sonando.remove(empresaId, aviso)) perdida(empresaId, aviso);
        }, TIMBRE_SEGUNDOS, TimeUnit.SECONDS);
        return "Le está sonando la llamada.";
    }

    @Override
    public Map<String, Object> pendiente(ContextoAutenticacion contexto) {
        Aviso aviso = sonando.get(contexto.empresaId());
        if (aviso == null) return Map.of("miembroId", 0, "motivo", "");
        return Map.of("miembroId", aviso.miembroId(), "motivo", aviso.motivo());
    }

    @Override
    public void atender(ContextoAutenticacion contexto) {
        sonando.remove(contexto.empresaId());
    }

    @Override
    public String motivo(Long empresaId, Long miembroId) {
        Aviso aviso = ultimo.get(empresaId);
        boolean vigente = aviso != null && aviso.miembroId().equals(miembroId) && System.currentTimeMillis() - aviso.desde() < ENTRE_LLAMADAS_MS;
        return vigente ? aviso.motivo() : null;
    }

    private void perdida(Long empresaId, Aviso aviso) {
        Llamada llamada = new Llamada();
        llamada.setMiembroId(aviso.miembroId());
        llamada.setMotivo(aviso.motivo().length() > 240 ? aviso.motivo().substring(0, 240) : aviso.motivo());
        llamada.setTipo("Perdida");
        llamada.setSegundos(0);
        datos.crearLlamada(empresaId, llamada, aviso.actor());
        eventos.cambio(empresaId, "comunicaciones");
    }

    private boolean noMolestar(Long usuarioId) {
        Usuario usuario = usuarios.porId(usuarioId);
        if (usuario == null || usuario.getAjustes() == null || usuario.getAjustes().isBlank()) return false;
        try {
            JsonNode ajustes = JSON.readTree(usuario.getAjustes());
            if (!ajustes.path("silencio").asBoolean(false)) return false;
            LocalTime desde = hora(ajustes.path("desde").asString(""));
            LocalTime hasta = hora(ajustes.path("hasta").asString(""));
            if (desde == null || hasta == null) return false;
            LocalTime ahora = LocalTime.now();
            return desde.isBefore(hasta) ? !ahora.isBefore(desde) && ahora.isBefore(hasta) : !ahora.isBefore(desde) || ahora.isBefore(hasta);
        } catch (Exception error) {
            return false;
        }
    }

    private static LocalTime hora(String texto) {
        Matcher m = Pattern.compile("(\\d{1,2}):(\\d{2})\\s*([ap])?").matcher(texto.toLowerCase());
        if (!m.find()) return null;
        int h = Integer.parseInt(m.group(1));
        if ("p".equals(m.group(3)) && h < 12) h += 12;
        if ("a".equals(m.group(3)) && h == 12) h = 0;
        return LocalTime.of(h % 24, Integer.parseInt(m.group(2)) % 60);
    }
}
