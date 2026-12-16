package com.gooservis.andestral.DAO.Estaciones;

import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.Models.Estaciones.Estacion;
import com.gooservis.andestral.Parameters.Estaciones.EstacionAgregarParameters;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class EstacionDAO implements EstacionDataSet {
    private static final String SELECT = "SELECT t.* FROM Estaciones t ";
    private final JdbcTemplate jdbc;

    public EstacionDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Estacion> findAll(Long empresaId) {
        List<Estacion> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.estado<>'Eliminado' ORDER BY t.estacionId", this::mapear, empresaId);
        return lista;
    }

    @Override
    public Estacion findById(Long empresaId, Long id) {
        List<Estacion> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.estacionId=? AND t.estado<>'Eliminado'", this::mapear, empresaId, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    private Estacion mapear(ResultSet rs, int fila) throws SQLException {
        Estacion item = new BeanPropertyRowMapper<>(Estacion.class) {
            @Override
            protected Object getColumnValue(ResultSet r, int indice, java.beans.PropertyDescriptor pd) throws SQLException {
                if (List.class.equals(pd.getPropertyType())) return Texto.separar(r.getString(indice));
                return super.getColumnValue(r, indice, pd);
            }
        }.mapRow(rs, fila);
        return item;
    }

    @Override
    public Long create(Long empresaId, EstacionAgregarParameters p, String actor) {
        String sql = "INSERT INTO Estaciones (estacionUuid, empresaId, nombre, sistema, motores, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?)";
        Object[] valores = {UUID.randomUUID().toString(), empresaId, p.getNombre(), p.getSistema(), Texto.unir(p.getMotores()), actor};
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
    public void update(Long empresaId, Long id, EstacionAgregarParameters p, String actor) {
        jdbc.update("UPDATE Estaciones SET nombre=?, sistema=?, motores=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE estacionId=? AND empresaId=? AND estado<>'Eliminado'",
                p.getNombre(), p.getSistema(), Texto.unir(p.getMotores()), actor, id, empresaId);
    }

    @Override
    public void delete(Long empresaId, Long id, String actor) {
        jdbc.update("UPDATE Estaciones SET estado='Eliminado', fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE estacionId=? AND empresaId=?", actor, id, empresaId);
    }
}
