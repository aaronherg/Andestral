package com.gooservis.andestral.Services.Equipo;

import com.gooservis.andestral.Models.Equipo.Rol;
import com.gooservis.andestral.Parameters.Equipo.RolActualizarParameters;
import com.gooservis.andestral.Parameters.Equipo.RolAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface RolService {
    List<Rol> listar(ContextoAutenticacion contexto);

    Rol obtener(ContextoAutenticacion contexto, Long id);

    Rol crear(ContextoAutenticacion contexto, RolAgregarParameters parametro);

    Rol actualizar(ContextoAutenticacion contexto, RolActualizarParameters parametro);

    void eliminar(ContextoAutenticacion contexto, Long id);
}
