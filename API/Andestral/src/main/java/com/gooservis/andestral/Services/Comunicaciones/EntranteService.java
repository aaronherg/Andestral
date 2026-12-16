package com.gooservis.andestral.Services.Comunicaciones;

import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.Map;

public interface EntranteService {
    String llamar(ContextoAutenticacion contexto, Long miembroId, String motivo);
    Map<String, Object> pendiente(ContextoAutenticacion contexto);
    void atender(ContextoAutenticacion contexto);
    String motivo(Long empresaId, Long miembroId);
}
