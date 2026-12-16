package com.gooservis.andestral.Services.Proyectos;

import com.gooservis.andestral.Models.Proyectos.Entrega;
import com.gooservis.andestral.Models.Proyectos.Mensaje;
import com.gooservis.andestral.Models.Proyectos.Tarea;
import com.gooservis.andestral.Parameters.Proyectos.SeguimientoParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface SeguimientoService {
    Tarea cambiarEstado(ContextoAutenticacion contexto, SeguimientoParameters p);

    Tarea agregarPaso(ContextoAutenticacion contexto, SeguimientoParameters p);

    Tarea marcarPaso(ContextoAutenticacion contexto, SeguimientoParameters p);

    Tarea anotar(ContextoAutenticacion contexto, SeguimientoParameters p);

    List<Mensaje> mensajes(ContextoAutenticacion contexto, SeguimientoParameters p);

    List<Mensaje> enviar(ContextoAutenticacion contexto, SeguimientoParameters p);

    List<Entrega> entregas(ContextoAutenticacion contexto);

    Entrega resolver(ContextoAutenticacion contexto, SeguimientoParameters p);
}
