package com.gooservis.andestral.DAO.Proyectos;

import com.gooservis.andestral.Models.Proyectos.Entrega;
import com.gooservis.andestral.Models.Proyectos.Mensaje;
import java.util.List;

public interface SeguimientoDataSet {
    void agregarPaso(Long empresaId, Long tareaId, String texto, String actor);

    void marcarPaso(Long empresaId, Long pasoId, boolean hecho, String actor);

    void agregarNota(Long empresaId, Long tareaId, Long miembroId, String texto, boolean cambio, String actor);

    void cambiarEstadoTarea(Long empresaId, Long tareaId, String estadoTarea, String actor);

    List<Mensaje> mensajes(Long empresaId, Long proyectoId);

    Long agregarMensaje(Long empresaId, Long proyectoId, Long miembroId, String texto, String tareas, String actor);

    List<Entrega> entregas(Long empresaId);

    Entrega entrega(Long empresaId, Long entregaId);

    Long crearEntrega(Long empresaId, Entrega entrega, String actor);

    void actualizarEntrega(Long empresaId, Entrega entrega, String actor);
}
