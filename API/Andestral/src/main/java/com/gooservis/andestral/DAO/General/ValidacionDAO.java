package com.gooservis.andestral.DAO.General;

import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ValidacionDAO implements ValidacionDataSet {
    private static final Map<String, String> CONSULTAS = Map.of(
            "rol", "SELECT COUNT(*) FROM Roles WHERE rolId=? AND empresaId=? AND estado<>'Eliminado'",
            "miembro", "SELECT COUNT(*) FROM Miembros WHERE miembroId=? AND empresaId=? AND estado<>'Eliminado'",
            "proyecto", "SELECT COUNT(*) FROM Proyectos WHERE proyectoId=? AND empresaId=? AND estado<>'Eliminado'",
            "tarea", "SELECT COUNT(*) FROM Tareas WHERE tareaId=? AND empresaId=? AND estado<>'Eliminado'",
            "estacion", "SELECT COUNT(*) FROM Estaciones WHERE estacionId=? AND empresaId=? AND estado<>'Eliminado'");
    private final JdbcTemplate jdbc;

    public ValidacionDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean existe(String entidad, Long id, Long empresaId) {
        Integer total = jdbc.queryForObject(CONSULTAS.get(entidad), Integer.class, id, empresaId);
        return total != null && total > 0;
    }
}
