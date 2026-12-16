package com.gooservis.andestral.DAO.Proyectos;

import com.gooservis.andestral.Models.Proyectos.Nota;
import com.gooservis.andestral.Models.Proyectos.Paso;
import com.gooservis.andestral.Models.Proyectos.Tarea;
import com.gooservis.andestral.Parameters.Proyectos.TareaAgregarParameters;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class TareaDAO implements TareaDataSet {
    private static final String SELECT = "SELECT t.* FROM Tareas t ";
    private final JdbcTemplate jdbc;

    public TareaDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Tarea> findAll(Long empresaId) {
        List<Tarea> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.estado<>'Eliminado' ORDER BY t.tareaId", new BeanPropertyRowMapper<>(Tarea.class), empresaId);
        completar(lista);
        return lista;
    }

    @Override
    public Tarea findById(Long empresaId, Long id) {
        List<Tarea> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.tareaId=? AND t.estado<>'Eliminado'", new BeanPropertyRowMapper<>(Tarea.class), empresaId, id);
        completar(lista);
        return lista.isEmpty() ? null : lista.get(0);
    }

    private void completar(List<Tarea> lista) {
        for (Tarea item : lista) {
            item.setPasos(jdbc.query("SELECT * FROM Pasos WHERE tareaId=? AND estado<>'Eliminado' ORDER BY pasoId", new BeanPropertyRowMapper<>(Paso.class), item.getTareaId()));
            item.setNotas(jdbc.query("SELECT * FROM Notas WHERE tareaId=? AND estado<>'Eliminado' ORDER BY notaId", new BeanPropertyRowMapper<>(Nota.class), item.getTareaId()));
            item.setResponsables(jdbc.queryForList("SELECT miembroId FROM TareaResponsables WHERE tareaId=? ORDER BY miembroId", Long.class, item.getTareaId()));
        }
    }

    @Override
    public Long create(Long empresaId, TareaAgregarParameters p, String actor) {
        String sql = "INSERT INTO Tareas (tareaUuid, empresaId, proyectoId, titulo, descripcion, estadoTarea, prioridad, creadaPorMiembroId, fechaInicio, fechaFin, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[] valores = {UUID.randomUUID().toString(), empresaId, p.getProyectoId(), p.getTitulo(), p.getDescripcion(), p.getEstadoTarea(), p.getPrioridad(), p.getCreadaPorMiembroId(), p.getFechaInicio(), p.getFechaFin(), actor};
        GeneratedKeyHolder llave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < valores.length; i++) ps.setObject(i + 1, valores[i]);
            return ps;
        }, llave);
        Long id = llave.getKey().longValue();
        relaciones(id, p);
        return id;
    }

    @Override
    public void update(Long empresaId, Long id, TareaAgregarParameters p, String actor) {
        jdbc.update("UPDATE Tareas SET proyectoId=?, titulo=?, descripcion=?, estadoTarea=?, prioridad=?, creadaPorMiembroId=?, fechaInicio=?, fechaFin=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE tareaId=? AND empresaId=? AND estado<>'Eliminado'",
                p.getProyectoId(), p.getTitulo(), p.getDescripcion(), p.getEstadoTarea(), p.getPrioridad(), p.getCreadaPorMiembroId(), p.getFechaInicio(), p.getFechaFin(), actor, id, empresaId);
        relaciones(id, p);
    }

    private void relaciones(Long id, TareaAgregarParameters p) {
        if (p.getResponsables() != null) {
            jdbc.update("DELETE FROM TareaResponsables WHERE tareaId=?", id);
            for (Long valor : p.getResponsables().stream().distinct().toList()) jdbc.update("INSERT INTO TareaResponsables (tareaId, miembroId) VALUES (?, ?)", id, valor);
        }
    }

    @Override
    public void delete(Long empresaId, Long id, String actor) {
        jdbc.update("UPDATE Tareas SET estado='Eliminado', fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE tareaId=? AND empresaId=?", actor, id, empresaId);
    }
}
