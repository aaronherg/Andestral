package com.gooservis.andestral.DAO.Permisos;

import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.Models.Permisos.Autorizacion;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionAgregarParameters;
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
public class AutorizacionDAO implements AutorizacionDataSet {
    private static final String SELECT = "SELECT t.* FROM Autorizaciones t ";
    private final JdbcTemplate jdbc;

    public AutorizacionDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Autorizacion> findAll(Long empresaId) {
        List<Autorizacion> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.estado<>'Eliminado' ORDER BY t.autorizacionId DESC", this::mapear, empresaId);
        return lista;
    }

    @Override
    public Autorizacion findById(Long empresaId, Long id) {
        List<Autorizacion> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.autorizacionId=? AND t.estado<>'Eliminado'", this::mapear, empresaId, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    private Autorizacion mapear(ResultSet rs, int fila) throws SQLException {
        Autorizacion item = new BeanPropertyRowMapper<>(Autorizacion.class) {
            @Override
            protected Object getColumnValue(ResultSet r, int indice, java.beans.PropertyDescriptor pd) throws SQLException {
                if (List.class.equals(pd.getPropertyType())) return Texto.separar(r.getString(indice));
                return super.getColumnValue(r, indice, pd);
            }
        }.mapRow(rs, fila);
        return item;
    }

    @Override
    public Long create(Long empresaId, AutorizacionAgregarParameters p, String actor) {
        String sql = "INSERT INTO Autorizaciones (autorizacionUuid, empresaId, miembroId, titulo, motivo, urgente, cadena, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Object[] valores = {UUID.randomUUID().toString(), empresaId, p.getMiembroId(), p.getTitulo(), p.getMotivo(), p.getUrgente(), Texto.unir(p.getCadena()), actor};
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
    public void update(Long empresaId, Long id, AutorizacionAgregarParameters p, String actor) {
        jdbc.update("UPDATE Autorizaciones SET miembroId=?, titulo=?, motivo=?, urgente=?, cadena=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE autorizacionId=? AND empresaId=? AND estado<>'Eliminado'",
                p.getMiembroId(), p.getTitulo(), p.getMotivo(), p.getUrgente(), Texto.unir(p.getCadena()), actor, id, empresaId);
    }

    @Override
    public void delete(Long empresaId, Long id, String actor) {
        jdbc.update("UPDATE Autorizaciones SET estado='Eliminado', fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE autorizacionId=? AND empresaId=?", actor, id, empresaId);
    }
}
