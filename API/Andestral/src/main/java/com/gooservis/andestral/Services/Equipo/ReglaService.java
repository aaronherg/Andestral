package com.gooservis.andestral.Services.Equipo;

import com.gooservis.andestral.Models.Equipo.Regla;
import com.gooservis.andestral.Parameters.Equipo.ReglaActualizarParameters;
import com.gooservis.andestral.Parameters.Equipo.ReglaAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface ReglaService {
    List<Regla> listar(ContextoAutenticacion contexto);

    Regla obtener(ContextoAutenticacion contexto, Long id);

    Regla crear(ContextoAutenticacion contexto, ReglaAgregarParameters parametro);

    Regla actualizar(ContextoAutenticacion contexto, ReglaActualizarParameters parametro);

    void eliminar(ContextoAutenticacion contexto, Long id);
}
