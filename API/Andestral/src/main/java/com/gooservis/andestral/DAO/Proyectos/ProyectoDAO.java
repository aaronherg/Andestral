package com.gooservis.andestral.DAO.Proyectos;

import com.gooservis.andestral.Models.Proyectos.Proyecto;
import com.gooservis.andestral.Parameters.Proyectos.ProyectoAgregarParameters;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ProyectoDAO implements ProyectoDataSet {
    private static final String SELECT = "SELECT t.* FROM Proyectos t ";
    private final JdbcTemplate jdbc;

    public ProyectoDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<java.util.Map<String, Object>> autonomosConPendientes() {
        return jdbc.queryForList("SELECT p.proyectoId, p.empresaId, u.usuarioId, u.usuarioUuid, TRIM(CONCAT(u.nombres, ' ', u.apellidos)) AS nombre "
                + "FROM Proyectos p JOIN Usuarios u ON u.empresaId=p.empresaId AND u.estado<>'Eliminado' WHERE p.autonomo=1 AND p.estado<>'Eliminado' "
                + "AND EXISTS (SELECT 1 FROM Tareas t WHERE t.proyectoId=p.proyectoId AND t.estado<>'Eliminado' AND t.estadoTarea IN ('PorHacer','EnCurso'))");
    }

    @Override
    public List<Proyecto> findAll(Long empresaId) {
        List<Proyecto> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.estado<>'Eliminado' ORDER BY t.proyectoId", new BeanPropertyRowMapper<>(Proyecto.class), empresaId);
        completar(lista);
        return lista;
    }

    @Override
    public Proyecto findById(Long empresaId, Long id) {
        List<Proyecto> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.proyectoId=? AND t.estado<>'Eliminado'", new BeanPropertyRowMapper<>(Proyecto.class), empresaId, id);
        completar(lista);
        return lista.isEmpty() ? null : lista.get(0);
    }

    private void completar(List<Proyecto> lista) {
        for (Proyecto item : lista) {
            item.setIntegrantes(jdbc.queryForList("SELECT miembroId FROM ProyectoIntegrantes WHERE proyectoId=? ORDER BY miembroId", Long.class, item.getProyectoId()));
        }
    }

    @Override
    public Long create(Long empresaId, ProyectoAgregarParameters p, String actor) {
        String sql = "INSERT INTO Proyectos (proyectoUuid, empresaId, nombre, objetivo, fechaInicio, fechaEntrega, estacionId, revisionObligatoria, autonomo, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[] valores = {UUID.randomUUID().toString(), empresaId, p.getNombre(), p.getObjetivo(), p.getFechaInicio(), p.getFechaEntrega(), p.getEstacionId(), p.getRevisionObligatoria(), p.getAutonomo(), actor};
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
    public void update(Long empresaId, Long id, ProyectoAgregarParameters p, String actor) {
        jdbc.update("UPDATE Proyectos SET nombre=?, objetivo=?, fechaInicio=?, fechaEntrega=?, estacionId=?, revisionObligatoria=?, autonomo=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE proyectoId=? AND empresaId=? AND estado<>'Eliminado'",
                p.getNombre(), p.getObjetivo(), p.getFechaInicio(), p.getFechaEntrega(), p.getEstacionId(), p.getRevisionObligatoria(), p.getAutonomo(), actor, id, empresaId);
        relaciones(id, p);
    }

    private void relaciones(Long id, ProyectoAgregarParameters p) {
        if (p.getIntegrantes() != null) {
            jdbc.update("DELETE FROM ProyectoIntegrantes WHERE proyectoId=?", id);
            for (Long valor : p.getIntegrantes().stream().distinct().toList()) jdbc.update("INSERT INTO ProyectoIntegrantes (proyectoId, miembroId) VALUES (?, ?)", id, valor);
        }
    }

    @Override
    public void delete(Long empresaId, Long id, String actor) {
        jdbc.update("UPDATE Proyectos SET estado='Eliminado', fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE proyectoId=? AND empresaId=?", actor, id, empresaId);
    }
}
