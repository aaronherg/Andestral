package com.gooservis.andestral.Services.Notificaciones;

import com.gooservis.andestral.Security.ContextoAutenticacion;

public interface NotificacionService {
    void avisar(ContextoAutenticacion contexto, String preferencia, String titulo, String mensaje, String detalle);
}
