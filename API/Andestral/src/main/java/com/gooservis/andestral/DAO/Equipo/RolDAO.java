package com.gooservis.andestral.DAO.Equipo;

import com.gooservis.andestral.Models.Equipo.Rol;
import com.gooservis.andestral.Parameters.Equipo.RolAgregarParameters;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RolDAO implements RolDataSet {
    private static final String SELECT = "SELECT t.* FROM Roles t ";
    private final JdbcTemplate jdbc;

    public RolDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Rol> findAll(Long empresaId) {
        List<Rol> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.estado<>'Eliminado' ORDER BY t.nombre", new BeanPropertyRowMapper<>(Rol.class), empresaId);
        completar(lista);
        return lista;
    }

    @Override
    public Rol findById(Long empresaId, Long id) {
        List<Rol> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.rolId=? AND t.estado<>'Eliminado'", new BeanPropertyRowMapper<>(Rol.class), empresaId, id);
        completar(lista);
        return lista.isEmpty() ? null : lista.get(0);
    }

    private void completar(List<Rol> lista) {
        for (Rol item : lista) {
            Map<String, String> acciones = new LinkedHashMap<>();
            jdbc.query("SELECT accion, nivel FROM RolAcciones WHERE rolId=?", rs -> {
                acciones.put(rs.getString(1), rs.getString(2));
            }, item.getRolId());
            item.setAcciones(acciones);
        }
    }

    @Override
    public Long create(Long empresaId, RolAgregarParameters p, String actor) {
        String sql = "INSERT INTO Roles (rolUuid, empresaId, nombre, descripcion, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?)";
        Object[] valores = {UUID.randomUUID().toString(), empresaId, p.getNombre(), p.getDescripcion(), actor};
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
    public void update(Long empresaId, Long id, RolAgregarParameters p, String actor) {
        jdbc.update("UPDATE Roles SET nombre=?, descripcion=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE rolId=? AND empresaId=? AND estado<>'Eliminado'",
                p.getNombre(), p.getDescripcion(), actor, id, empresaId);
        relaciones(id, p);
    }

    private void relaciones(Long id, RolAgregarParameters p) {
        if (p.getAcciones() != null) {
            jdbc.update("DELETE FROM RolAcciones WHERE rolId=?", id);
            p.getAcciones().forEach((clave, valor) -> jdbc.update("INSERT INTO RolAcciones (rolId, accion, nivel) VALUES (?, ?, ?)", id, clave, valor));
        }
    }

    @Override
    public void delete(Long empresaId, Long id, String actor) {
        jdbc.update("UPDATE Roles SET estado='Eliminado', fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE rolId=? AND empresaId=?", actor, id, empresaId);
    }
}
