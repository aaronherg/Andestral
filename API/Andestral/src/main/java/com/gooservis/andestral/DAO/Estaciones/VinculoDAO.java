package com.gooservis.andestral.DAO.Estaciones;

import com.gooservis.andestral.Componentes.Insercion;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VinculoDAO implements VinculoDataSet {
    private final JdbcTemplate jdbc;

    public VinculoDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void crearCodigo(Long empresaId, String codigoHash, Timestamp expira) {
        jdbc.update("UPDATE CodigosVerificacion SET estado='Eliminado' WHERE proposito='Vincular' AND correo=?", String.valueOf(empresaId));
        jdbc.update("INSERT INTO CodigosVerificacion (codigoUuid, correo, proposito, codigoHash, desafio, expira) VALUES (?, ?, 'Vincular', ?, ?, ?)",
                UUID.randomUUID().toString(), String.valueOf(empresaId), codigoHash, UUID.randomUUID().toString(), expira);
    }

    @Override
    public Long empresaPorCodigo(String codigoHash) {
        return jdbc.queryForList("SELECT correo FROM CodigosVerificacion WHERE proposito='Vincular' AND codigoHash=? AND estado='Activo' AND expira>NOW(3)", String.class, codigoHash)
                .stream().findFirst().map(Long::valueOf).orElse(null);
    }

    @Override
    public void consumir(String codigoHash) {
        jdbc.update("UPDATE CodigosVerificacion SET estado='Eliminado' WHERE proposito='Vincular' AND codigoHash=?", codigoHash);
    }

    @Override
    public Long crearEstacion(Long empresaId, String nombre, String sistema, String motores, String tokenHash) {
        return Insercion.ejecutar(jdbc, "INSERT INTO Estaciones (estacionUuid, empresaId, nombre, sistema, motores, tokenHash) VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), empresaId, nombre, sistema, motores, tokenHash);
    }

    @Override
    public Long[] estacionPorToken(String tokenHash) {
        return jdbc.query("SELECT estacionId, empresaId FROM Estaciones WHERE tokenHash=? AND estado<>'Eliminado'", (rs, i) -> new Long[]{rs.getLong(1), rs.getLong(2)}, tokenHash)
                .stream().findFirst().orElse(null);
    }

    @Override
    public void marcar(Long estacionId, boolean conectada) {
        jdbc.update("UPDATE Estaciones SET conectada=?, ultimaConexion=NOW(3) WHERE estacionId=?", conectada, estacionId);
    }

    @Override
    public String estacionUuid(Long estacionId) {
        return jdbc.queryForList("SELECT estacionUuid FROM Estaciones WHERE estacionId=?", String.class, estacionId).stream().findFirst().orElse(null);
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> proyectos(Long estacionId) {
        return jdbc.queryForList("SELECT proyectoId, nombre FROM Proyectos WHERE estacionId=? AND estado<>'Eliminado' ORDER BY nombre", estacionId);
    }

    @Override
    public void apagarTodas() {
        jdbc.update("UPDATE Estaciones SET conectada=0");
    }

    @Override
    public void asignarProyectos(Long empresaId, Long estacionId, List<Long> proyectos) {
        jdbc.update("UPDATE Proyectos SET estacionId=NULL, fechaModificacion=NOW(3), version=version+1 WHERE empresaId=? AND estacionId=?", empresaId, estacionId);
        proyectos.forEach(id -> jdbc.update("UPDATE Proyectos SET estacionId=?, fechaModificacion=NOW(3), version=version+1 WHERE empresaId=? AND proyectoId=?", estacionId, empresaId, id));
    }
}
