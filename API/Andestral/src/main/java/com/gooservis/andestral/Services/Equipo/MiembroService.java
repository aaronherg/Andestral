package com.gooservis.andestral.Services.Equipo;

import com.gooservis.andestral.Models.Equipo.Miembro;
import com.gooservis.andestral.Parameters.Equipo.MiembroActualizarParameters;
import com.gooservis.andestral.Parameters.Equipo.MiembroAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface MiembroService {
    List<Miembro> listar(ContextoAutenticacion contexto);

    Miembro obtener(ContextoAutenticacion contexto, Long id);

    Miembro crear(ContextoAutenticacion contexto, MiembroAgregarParameters parametro);

    Miembro actualizar(ContextoAutenticacion contexto, MiembroActualizarParameters parametro);

    void eliminar(ContextoAutenticacion contexto, Long id);
}
