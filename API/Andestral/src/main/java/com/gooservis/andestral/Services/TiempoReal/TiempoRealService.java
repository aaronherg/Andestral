package com.gooservis.andestral.Services.TiempoReal;

import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.Map;

public interface TiempoRealService {
    Map<String, Object> credencial(ContextoAutenticacion contexto);
    void publicar(Long empresaId, Object mensaje);
    Map<String, Object> credencialEstacion(String estacionUuid);
    void avisarEstacion(String estacionUuid);
}
