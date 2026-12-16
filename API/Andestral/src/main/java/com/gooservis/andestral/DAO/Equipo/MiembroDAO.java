package com.gooservis.andestral.DAO.Equipo;

import com.gooservis.andestral.Models.Equipo.Miembro;
import com.gooservis.andestral.Parameters.Equipo.MiembroAgregarParameters;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class MiembroDAO implements MiembroDataSet {
    private static final String SELECT = "SELECT t.* FROM Miembros t ";
    private final JdbcTemplate jdbc;

    public MiembroDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Miembro> findAll(Long empresaId) {
        List<Miembro> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.estado<>'Eliminado' ORDER BY t.agente DESC, t.miembroId", new BeanPropertyRowMapper<>(Miembro.class), empresaId);
        return lista;
    }

    @Override
    public Miembro findById(Long empresaId, Long id) {
        List<Miembro> lista = jdbc.query(SELECT + "WHERE t.empresaId=? AND t.miembroId=? AND t.estado<>'Eliminado'", new BeanPropertyRowMapper<>(Miembro.class), empresaId, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public Long create(Long empresaId, MiembroAgregarParameters p, String actor) {
        String sql = "INSERT INTO Miembros (miembroUuid, empresaId, nombre, agente, rolId, especialidad, motorCodigo, modelo, modo, esfuerzo, instrucciones, busquedaWeb, limiteTarea, palabra, conectado, voz, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Object[] valores = {UUID.randomUUID().toString(), empresaId, p.getNombre(), p.getAgente(), p.getRolId(), p.getEspecialidad(), p.getMotorCodigo(), p.getModelo(), p.getModo(), p.getEsfuerzo(), p.getInstrucciones(), p.getBusquedaWeb(), p.getLimiteTarea(), p.getPalabra(), p.getConectado(), p.getVoz(), actor};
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
    public void update(Long empresaId, Long id, MiembroAgregarParameters p, String actor) {
        jdbc.update("UPDATE Miembros SET nombre=?, agente=?, rolId=?, especialidad=?, motorCodigo=?, modelo=?, modo=?, esfuerzo=?, instrucciones=?, busquedaWeb=?, limiteTarea=?, palabra=?, conectado=?, voz=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE miembroId=? AND empresaId=? AND estado<>'Eliminado'",
                p.getNombre(), p.getAgente(), p.getRolId(), p.getEspecialidad(), p.getMotorCodigo(), p.getModelo(), p.getModo(), p.getEsfuerzo(), p.getInstrucciones(), p.getBusquedaWeb(), p.getLimiteTarea(), p.getPalabra(), p.getConectado(), p.getVoz(), actor, id, empresaId);
    }

    @Override
    public void guardarVoz(Long empresaId, Long id, String voz) {
        jdbc.update("UPDATE Miembros SET voz=? WHERE miembroId=? AND empresaId=?", voz, id, empresaId);
    }

    @Override
    public void delete(Long empresaId, Long id, String actor) {
        jdbc.update("UPDATE Miembros SET estado='Eliminado', fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE miembroId=? AND empresaId=?", actor, id, empresaId);
    }
}
