package com.gooservis.andestral.Services.Proyectos;

import com.gooservis.andestral.Models.Proyectos.Proyecto;
import com.gooservis.andestral.Parameters.Proyectos.ProyectoActualizarParameters;
import com.gooservis.andestral.Parameters.Proyectos.ProyectoAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface ProyectoService {
    List<Proyecto> listar(ContextoAutenticacion contexto);

    Proyecto obtener(ContextoAutenticacion contexto, Long id);

    Proyecto crear(ContextoAutenticacion contexto, ProyectoAgregarParameters parametro);

    Proyecto actualizar(ContextoAutenticacion contexto, ProyectoActualizarParameters parametro);

    void eliminar(ContextoAutenticacion contexto, Long id);
}
