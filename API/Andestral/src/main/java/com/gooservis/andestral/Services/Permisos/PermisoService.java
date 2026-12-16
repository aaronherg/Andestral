package com.gooservis.andestral.Services.Permisos;

import com.gooservis.andestral.Models.Permisos.Autorizacion;
import com.gooservis.andestral.Models.Permisos.Registro;
import com.gooservis.andestral.Parameters.Permisos.RespuestaParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface PermisoService {
    Autorizacion responder(ContextoAutenticacion contexto, RespuestaParameters p);

    List<Registro> registros(ContextoAutenticacion contexto);
}
