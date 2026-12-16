package com.gooservis.andestral.Services.Comunicaciones;

import com.gooservis.andestral.Models.Comunicaciones.Llamada;
import com.gooservis.andestral.Models.Comunicaciones.Reunion;
import com.gooservis.andestral.Parameters.Comunicaciones.ReunionParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface ComunicacionService {
    List<Reunion> reuniones(ContextoAutenticacion contexto);

    Reunion agendar(ContextoAutenticacion contexto, ReunionParameters p);

    Reunion cerrar(ContextoAutenticacion contexto, ReunionParameters p);

    Reunion acordar(ContextoAutenticacion contexto, ReunionParameters p);

    List<Llamada> llamadas(ContextoAutenticacion contexto);
    void registrarLlamada(ContextoAutenticacion contexto, com.gooservis.andestral.Parameters.Comunicaciones.LlamadaParameters p);
}
