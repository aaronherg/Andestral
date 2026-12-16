package com.gooservis.andestral.DAO.Permisos;

import com.gooservis.andestral.Models.Permisos.Registro;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RegistroDAO implements RegistroDataSet {
    private final JdbcTemplate jdbc;

    public RegistroDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void anotar(Long empresaId, String quien, String accion, String actor) {
        jdbc.update("INSERT INTO Registros (registroUuid, empresaId, quien, accion, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), empresaId, quien, accion.length() > 300 ? accion.substring(0, 300) : accion, actor);
    }

    @Override
    public List<Registro> findAll(Long empresaId) {
        return jdbc.query("SELECT * FROM Registros WHERE empresaId=? AND estado<>'Eliminado' ORDER BY registroId DESC LIMIT 300", new BeanPropertyRowMapper<>(Registro.class), empresaId);
    }

    @Override
    public void responder(Long empresaId, Long autorizacionId, String estadoAutorizacion, String nota, String actor) {
        jdbc.update("UPDATE Autorizaciones SET estadoAutorizacion=?, nota=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE autorizacionId=? AND empresaId=? AND estadoAutorizacion='Pendiente'",
                estadoAutorizacion, nota, actor, autorizacionId, empresaId);
    }
}
