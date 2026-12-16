package com.gooservis.andestral.DAO.Motores;

import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.Models.Motores.Motor;
import com.gooservis.andestral.Parameters.Motores.MotorParameters;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MotorDAO implements MotorDataSet {
    private final JdbcTemplate jdbc;

    public MotorDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void crearCatalogo(Long empresaId, List<String> codigos, String actor) {
        for (String codigo : codigos) {
            jdbc.update("INSERT INTO Motores (motorUuid, empresaId, codigo, usuarioCreacionUuid) VALUES (?, ?, ?, ?)", UUID.randomUUID().toString(), empresaId, codigo, actor);
        }
    }

    @Override
    public List<Motor> findAll(Long empresaId) {
        return jdbc.query("SELECT * FROM Motores WHERE empresaId=? AND estado<>'Eliminado' ORDER BY motorId", this::mapear, empresaId);
    }

    @Override
    public Motor findByCodigo(Long empresaId, String codigo) {
        return jdbc.query("SELECT * FROM Motores WHERE empresaId=? AND codigo=? AND estado<>'Eliminado'", this::mapear, empresaId, codigo).stream().findFirst().orElse(null);
    }

    private Motor mapear(ResultSet rs, int fila) throws SQLException {
        return new BeanPropertyRowMapper<>(Motor.class) {
            @Override
            protected Object getColumnValue(ResultSet r, int indice, java.beans.PropertyDescriptor pd) throws SQLException {
                if (List.class.equals(pd.getPropertyType())) return Texto.separar(r.getString(indice));
                return super.getColumnValue(r, indice, pd);
            }
        }.mapRow(rs, fila);
    }

    @Override
    public void guardar(Long empresaId, MotorParameters p, String claveCifrada, String pista, String actor) {
        jdbc.update("UPDATE Motores SET acceso=?, estacionId=?, claveCifrada=COALESCE(?, claveCifrada), pista=COALESCE(?, pista), organizacion=?, proyectoExterno=?, limiteMensual=?, habilitados=?, conectado=1, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE empresaId=? AND codigo=?",
                p.getAcceso(), p.getEstacionId(), claveCifrada, pista, Texto.limpio(p.getOrganizacion()), Texto.limpio(p.getProyectoExterno()), p.getLimiteMensual(), Texto.unir(p.getHabilitados()), actor, empresaId, p.getCodigo());
    }

    @Override
    public void guardarModelos(Long empresaId, String codigo, List<String> modelos) {
        jdbc.update("UPDATE Motores SET modelosDisponibles=? WHERE empresaId=? AND codigo=?", Texto.unir(modelos), empresaId, codigo);
    }

    @Override
    public void desconectar(Long empresaId, String codigo, String actor) {
        jdbc.update("UPDATE Motores SET conectado=0, claveCifrada=NULL, pista='', estacionId=NULL, habilitados=NULL, modelosDisponibles=NULL, fechaModificacion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE empresaId=? AND codigo=?", actor, empresaId, codigo);
    }

    @Override
    public void sumarGasto(Long empresaId, String codigo, BigDecimal costo) {
        jdbc.update("UPDATE Motores SET gastado=IF(DATE_FORMAT(IFNULL(gastoDesde, NOW()),'%Y-%m')=DATE_FORMAT(NOW(),'%Y-%m'), gastado, 0)+?, gastoDesde=NOW() WHERE empresaId=? AND codigo=?", costo, empresaId, codigo);
    }
}
