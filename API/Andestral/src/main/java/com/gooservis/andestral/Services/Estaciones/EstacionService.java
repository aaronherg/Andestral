package com.gooservis.andestral.Services.Estaciones;

import com.gooservis.andestral.Models.Estaciones.Estacion;
import com.gooservis.andestral.Parameters.Estaciones.EstacionActualizarParameters;
import com.gooservis.andestral.Parameters.Estaciones.EstacionAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface EstacionService {
    List<Estacion> listar(ContextoAutenticacion contexto);

    Estacion obtener(ContextoAutenticacion contexto, Long id);

    Estacion crear(ContextoAutenticacion contexto, EstacionAgregarParameters parametro);

    Estacion actualizar(ContextoAutenticacion contexto, EstacionActualizarParameters parametro);

    void eliminar(ContextoAutenticacion contexto, Long id);
}
