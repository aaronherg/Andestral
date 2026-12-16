package com.gooservis.andestral.DAO.Proyectos;

import com.gooservis.andestral.Componentes.Insercion;
import com.gooservis.andestral.Models.Proyectos.Entrega;
import com.gooservis.andestral.Models.Proyectos.Mensaje;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SeguimientoDAO implements SeguimientoDataSet {
    private final JdbcTemplate jdbc;

    public SeguimientoDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void agregarPaso(Long empresaId, Long tareaId, String texto, String actor) {
        jdbc.update("INSERT INTO Pasos (pasoUuid, empresaId, tareaId, texto, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?)", UUID.randomUUID().toString(), empresaId, tareaId, texto, actor);
    }

    @Override
    public void marcarPaso(Long empresaId, Long pasoId, boolean hecho, String actor) {
        jdbc.update("UPDATE Pasos SET hecho=?, fechaModificacion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE pasoId=? AND empresaId=?", hecho, actor, pasoId, empresaId);
    }

    @Override
    public void agregarNota(Long empresaId, Long tareaId, Long miembroId, String texto, boolean cambio, String actor) {
        jdbc.update("INSERT INTO Notas (notaUuid, empresaId, tareaId, miembroId, texto, cambio, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?)", UUID.randomUUID().toString(), empresaId, tareaId, miembroId, texto, cambio, actor);
    }

    @Override
    public void cambiarEstadoTarea(Long empresaId, Long tareaId, String estadoTarea, String actor) {
        jdbc.update("UPDATE Tareas SET estadoTarea=?, fechaInicio=IF(?<>'PorHacer', COALESCE(fechaInicio, CURRENT_DATE), fechaInicio), fechaFin=IF(?='Hecha', CURRENT_DATE, NULL), fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE tareaId=? AND empresaId=?",
                estadoTarea, estadoTarea, estadoTarea, actor, tareaId, empresaId);
    }

    @Override
    public List<Mensaje> mensajes(Long empresaId, Long proyectoId) {
        return jdbc.query("SELECT * FROM Mensajes WHERE empresaId=? AND proyectoId=? AND estado<>'Eliminado' ORDER BY mensajeId", new BeanPropertyRowMapper<>(Mensaje.class), empresaId, proyectoId);
    }

    @Override
    public Long agregarMensaje(Long empresaId, Long proyectoId, Long miembroId, String texto, String tareas, String actor) {
        return Insercion.ejecutar(jdbc, "INSERT INTO Mensajes (mensajeUuid, empresaId, proyectoId, miembroId, texto, tareas, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), empresaId, proyectoId, miembroId, texto, tareas, actor);
    }

    @Override
    public List<Entrega> entregas(Long empresaId) {
        return jdbc.query("SELECT * FROM Entregas WHERE empresaId=? AND estado<>'Eliminado' ORDER BY entregaId DESC LIMIT 200", new BeanPropertyRowMapper<>(Entrega.class), empresaId);
    }

    @Override
    public Entrega entrega(Long empresaId, Long entregaId) {
        return jdbc.query("SELECT * FROM Entregas WHERE empresaId=? AND entregaId=? AND estado<>'Eliminado'", new BeanPropertyRowMapper<>(Entrega.class), empresaId, entregaId).stream().findFirst().orElse(null);
    }

    @Override
    public Long crearEntrega(Long empresaId, Entrega e, String actor) {
        return Insercion.ejecutar(jdbc, "INSERT INTO Entregas (entregaUuid, empresaId, proyectoId, tareaId, miembroId, rama, resumen, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), empresaId, e.getProyectoId(), e.getTareaId(), e.getMiembroId(), e.getRama(), e.getResumen(), actor);
    }

    @Override
    public void actualizarEntrega(Long empresaId, Entrega e, String actor) {
        jdbc.update("UPDATE Entregas SET resumen=?, archivos=?, agregadas=?, quitadas=?, estadoEntrega=?, motivo=?, diferencias=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE entregaId=? AND empresaId=?",
                e.getResumen(), e.getArchivos(), e.getAgregadas() == null ? 0 : e.getAgregadas(), e.getQuitadas() == null ? 0 : e.getQuitadas(), e.getEstadoEntrega(), e.getMotivo(), e.getDiferencias(), actor, e.getEntregaId(), empresaId);
    }
}
