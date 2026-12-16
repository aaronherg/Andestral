package com.gooservis.andestral.Services.Proyectos;

import com.gooservis.andestral.Models.Proyectos.Tarea;
import com.gooservis.andestral.Parameters.Proyectos.TareaActualizarParameters;
import com.gooservis.andestral.Parameters.Proyectos.TareaAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface TareaService {
    List<Tarea> listar(ContextoAutenticacion contexto);

    Tarea obtener(ContextoAutenticacion contexto, Long id);

    Tarea crear(ContextoAutenticacion contexto, TareaAgregarParameters parametro);

    Tarea actualizar(ContextoAutenticacion contexto, TareaActualizarParameters parametro);

    void eliminar(ContextoAutenticacion contexto, Long id);
}
