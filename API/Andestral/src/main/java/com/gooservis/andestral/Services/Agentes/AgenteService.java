package com.gooservis.andestral.Services.Agentes;

import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.IA.Cerebro;
import java.util.List;
import java.util.function.Consumer;

public interface AgenteService {
    void responderProyecto(ContextoAutenticacion contexto, Long proyectoId, String texto);
    void coordinar(ContextoAutenticacion contexto, Long proyectoId);
    void coordinarDeMiembro(ContextoAutenticacion contexto, Long miembroId);
    List<java.util.Map<String, Object>> actividad(ContextoAutenticacion contexto);
    void trabajar(ContextoAutenticacion contexto, Long tareaId);
    void conversar(ContextoAutenticacion contexto, Long miembroId, List<Cerebro.Turno> historial, Consumer<String> fragmento);
}
