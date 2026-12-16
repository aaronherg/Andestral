package com.gooservis.andestral.DAO.Equipo;

import com.gooservis.andestral.Models.Equipo.Regla;
import com.gooservis.andestral.Parameters.Equipo.ReglaAgregarParameters;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ReglaDAO implements ReglaDataSet {
    private static final String SELECT = "SELECT t.* FROM Reglas t ";
    private final JdbcTemplate jdbc;

    public ReglaDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Regla> findAll(Long empresaId) {
        List<Regla> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.estado<>'Eliminado' ORDER BY t.reglaId", new BeanPropertyRowMapper<>(Regla.class), empresaId);
        return lista;
    }

    @Override
    public Regla findById(Long empresaId, Long id) {
        List<Regla> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.reglaId=? AND t.estado<>'Eliminado'", new BeanPropertyRowMapper<>(Regla.class), empresaId, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public Long create(Long empresaId, ReglaAgregarParameters p, String actor) {
        String sql = "INSERT INTO Reglas (reglaUuid, empresaId, titulo, detalle, activa, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?)";
        Object[] valores = {UUID.randomUUID().toString(), empresaId, p.getTitulo(), p.getDetalle(), p.getActiva(), actor};
        GeneratedKeyHolder llave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < valores.length; i++) ps.setObject(i + 1, valores[i]);
            return ps;
        }, llave);
        Long id = llave.getKey().longValue();
        return id;
    }

    @Override
    public void update(Long empresaId, Long id, ReglaAgregarParameters p, String actor) {
        jdbc.update("UPDATE Reglas SET titulo=?, detalle=?, activa=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE reglaId=? AND empresaId=? AND estado<>'Eliminado'",
                p.getTitulo(), p.getDetalle(), p.getActiva(), actor, id, empresaId);
    }

    @Override
    public void delete(Long empresaId, Long id, String actor) {
        jdbc.update("UPDATE Reglas SET estado='Eliminado', fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE reglaId=? AND empresaId=?", actor, id, empresaId);
    }
}
