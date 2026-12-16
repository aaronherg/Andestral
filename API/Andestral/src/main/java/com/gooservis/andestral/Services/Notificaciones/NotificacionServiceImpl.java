package com.gooservis.andestral.Services.Notificaciones;

import com.gooservis.andestral.Componentes.Correo.CorreoService;
import com.gooservis.andestral.Componentes.Correo.PlantillaCorreo;
import com.gooservis.andestral.DAO.Seguridad.AutenticacionDataSet;
import com.gooservis.andestral.Models.Seguridad.Usuario;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.Set;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class NotificacionServiceImpl implements NotificacionService {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final Set<String> CON_CORREO = Set.of("Pedidos de permiso");
    private final AutenticacionDataSet usuarios;
    private final CorreoService correo;

    public NotificacionServiceImpl(AutenticacionDataSet usuarios, CorreoService correo) {
        this.usuarios = usuarios;
        this.correo = correo;
    }

    @Override
    public void avisar(ContextoAutenticacion contexto, String preferencia, String titulo, String mensaje, String detalle) {
        Usuario usuario = usuarios.porId(contexto.usuarioId());
        if (usuario == null || !quiereCorreo(usuario.getAjustes(), preferencia)) return;
        correo.avisar(usuario.getCorreo(), titulo, PlantillaCorreo.aviso(preferencia, titulo, mensaje, detalle));
    }

    private boolean quiereCorreo(String ajustes, String preferencia) {
        if (ajustes == null || ajustes.isBlank()) return CON_CORREO.contains(preferencia);
        try {
            JsonNode canales = JSON.readTree(ajustes).path("canales").path(preferencia);
            if (canales.isMissingNode()) return CON_CORREO.contains(preferencia);
            for (JsonNode canal : canales) {
                if ("Correo".equals(canal.asString(""))) return true;
            }
            return false;
        } catch (Exception error) {
            return CON_CORREO.contains(preferencia);
        }
    }
}
