package com.gooservis.andestral.Services.Permisos;

import com.gooservis.andestral.Models.Permisos.Autorizacion;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionActualizarParameters;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface AutorizacionService {
    List<Autorizacion> listar(ContextoAutenticacion contexto);

    Autorizacion obtener(ContextoAutenticacion contexto, Long id);

    Autorizacion crear(ContextoAutenticacion contexto, AutorizacionAgregarParameters parametro);

    Autorizacion actualizar(ContextoAutenticacion contexto, AutorizacionActualizarParameters parametro);

    void eliminar(ContextoAutenticacion contexto, Long id);
}
