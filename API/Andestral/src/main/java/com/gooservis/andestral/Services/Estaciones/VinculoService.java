package com.gooservis.andestral.Services.Estaciones;

import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import java.util.Map;

public interface VinculoService {
    Map<String, Object> generarCodigo(ContextoAutenticacion contexto);

    Map<String, Object> vincular(String codigo, String nombre, String sistema, List<String> motores);

    void asignar(ContextoAutenticacion contexto, Long estacionId, List<Long> proyectos);
}
