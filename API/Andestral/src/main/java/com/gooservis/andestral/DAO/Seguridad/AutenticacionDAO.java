package com.gooservis.andestral.DAO.Seguridad;

import com.gooservis.andestral.Models.Seguridad.Acceso;
import com.gooservis.andestral.Models.Seguridad.Sesion;
import com.gooservis.andestral.Models.Seguridad.Usuario;
import com.gooservis.andestral.Parameters.Seguridad.AutenticacionParameters;
import com.gooservis.andestral.Parameters.Seguridad.CuentaParameters;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class AutenticacionDAO implements AutenticacionDataSet {
    private static final String USUARIO = "SELECT u.*, e.nombre AS empresa FROM Usuarios u JOIN Empresas e ON e.empresaId=u.empresaId ";
    private final JdbcTemplate jdbc;

    public AutenticacionDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long crearEmpresa(String nombre, String actor) {
        return insertar("INSERT INTO Empresas (empresaUuid, nombre, usuarioCreacionUuid) VALUES (?, ?, ?)", UUID.randomUUID().toString(), nombre, actor);
    }

    @Override
    public Long crearUsuario(Long empresaId, AutenticacionParameters p, String claveHash, String uuid) {
        return insertar("INSERT INTO Usuarios (usuarioUuid, empresaId, nombres, apellidos, correo, pais, prefijo, telefono, claveHash, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                uuid, empresaId, p.getNombres(), p.getApellidos(), p.getCorreo(), p.getPais(), p.getPrefijo(), p.getTelefono(), claveHash, uuid);
    }

    private Long insertar(String sql, Object... valores) {
        GeneratedKeyHolder llave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < valores.length; i++) ps.setObject(i + 1, valores[i]);
            return ps;
        }, llave);
        return llave.getKey().longValue();
    }

    @Override
    public Usuario porCorreo(String correo) {
        return jdbc.query(USUARIO + "WHERE u.correo=? AND u.estado='Activo'", new BeanPropertyRowMapper<>(Usuario.class), correo).stream().findFirst().orElse(null);
    }

    @Override
    public Usuario porId(Long usuarioId) {
        return jdbc.query(USUARIO + "WHERE u.usuarioId=? AND u.estado='Activo'", new BeanPropertyRowMapper<>(Usuario.class), usuarioId).stream().findFirst().orElse(null);
    }

    @Override
    public void intento(Long usuarioId, int intentos, Timestamp bloqueadoHasta) {
        jdbc.update("UPDATE Usuarios SET intentos=?, bloqueadoHasta=? WHERE usuarioId=?", intentos, bloqueadoHasta, usuarioId);
    }

    @Override
    public void actualizarPerfil(Long usuarioId, CuentaParameters p, String actor) {
        jdbc.update("UPDATE Usuarios SET nombres=?, apellidos=?, documento=?, correo=?, pais=?, prefijo=?, telefono=?, whatsapp=?, direccion=?, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE usuarioId=?",
                p.getNombres(), p.getApellidos(), p.getDocumento(), p.getCorreo(), p.getPais(), p.getPrefijo(), p.getTelefono(), p.getWhatsapp(), p.getDireccion(), actor, usuarioId);
    }

    @Override
    public void renombrarEmpresa(Long empresaId, String nombre) {
        jdbc.update("UPDATE Empresas SET nombre=?, fechaModificacion=NOW(3), version=version+1 WHERE empresaId=?", nombre, empresaId);
    }

    @Override
    public void actualizarClave(Long usuarioId, String claveHash) {
        jdbc.update("UPDATE Usuarios SET claveHash=?, intentos=0, bloqueadoHasta=NULL, fechaModificacion=NOW(3), version=version+1 WHERE usuarioId=?", claveHash, usuarioId);
    }

    @Override
    public void actualizarDosFactores(Long usuarioId, boolean activo) {
        jdbc.update("UPDATE Usuarios SET dosFactores=?, fechaModificacion=NOW(3), version=version+1 WHERE usuarioId=?", activo, usuarioId);
    }

    @Override
    public void actualizarAjustes(Long usuarioId, String ajustes) {
        jdbc.update("UPDATE Usuarios SET ajustes=? WHERE usuarioId=?", ajustes, usuarioId);
    }

    @Override
    public void crearSesion(Long usuarioId, String jti, AutenticacionParameters p, String tokenHuella, String actor) {
        jdbc.update("INSERT INTO Sesiones (sesionUuid, usuarioId, jti, dispositivo, plataforma, ip, tokenHuella, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), usuarioId, jti, p.getDispositivo(), p.getPlataforma(), p.getIp(), tokenHuella, actor);
    }

    @Override
    public Sesion sesionPorJti(String jti) {
        return jdbc.query("SELECT * FROM Sesiones WHERE jti=? AND estado='Activo'", new BeanPropertyRowMapper<>(Sesion.class), jti).stream().findFirst().orElse(null);
    }

    @Override
    public Sesion sesionPorHuella(String tokenHuella) {
        return jdbc.query("SELECT * FROM Sesiones WHERE tokenHuella=? AND estado<>'Eliminado' ORDER BY sesionId DESC LIMIT 1", new BeanPropertyRowMapper<>(Sesion.class), tokenHuella).stream().findFirst().orElse(null);
    }

    @Override
    public List<Sesion> sesiones(Long usuarioId) {
        return jdbc.query("SELECT * FROM Sesiones WHERE usuarioId=? AND estado='Activo' ORDER BY ultimaActividad DESC", new BeanPropertyRowMapper<>(Sesion.class), usuarioId);
    }

    @Override
    public void tocarSesion(String jti) {
        jdbc.update("UPDATE Sesiones SET ultimaActividad=NOW(3) WHERE jti=?", jti);
    }

    @Override
    public void cerrarSesion(Long usuarioId, Long sesionId) {
        jdbc.update("UPDATE Sesiones SET estado='Eliminado', tokenHuella=NULL WHERE usuarioId=? AND sesionId=?", usuarioId, sesionId);
    }

    @Override
    public void cerrarOtras(Long usuarioId, String jti) {
        jdbc.update("UPDATE Sesiones SET estado='Eliminado', tokenHuella=NULL WHERE usuarioId=? AND jti<>?", usuarioId, jti);
    }

    @Override
    public void cerrarTodas(Long usuarioId) {
        jdbc.update("UPDATE Sesiones SET estado='Eliminado', tokenHuella=NULL WHERE usuarioId=?", usuarioId);
    }

    @Override
    public void guardarHuella(String jti, String tokenHuella) {
        jdbc.update("UPDATE Sesiones SET tokenHuella=? WHERE jti=?", tokenHuella, jti);
    }

    @Override
    public void crearCodigo(String correo, String proposito, String codigoHash, String desafio, Timestamp expira) {
        jdbc.update("UPDATE CodigosVerificacion SET estado='Eliminado' WHERE correo=? AND proposito=?", correo, proposito);
        jdbc.update("INSERT INTO CodigosVerificacion (codigoUuid, correo, proposito, codigoHash, desafio, expira) VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), correo, proposito, codigoHash, desafio, expira);
    }

    @Override
    public String codigoVigente(String desafio, String proposito, String codigoHash) {
        List<String> correos = jdbc.queryForList("SELECT correo FROM CodigosVerificacion WHERE desafio=? AND proposito=? AND codigoHash=? AND estado='Activo' AND expira>NOW(3) AND intentos<6",
                String.class, desafio, proposito, codigoHash);
        if (correos.isEmpty()) jdbc.update("UPDATE CodigosVerificacion SET intentos=intentos+1 WHERE desafio=?", desafio);
        return correos.isEmpty() ? null : correos.get(0);
    }

    @Override
    public void usarCodigo(String desafio) {
        jdbc.update("UPDATE CodigosVerificacion SET estado='Eliminado' WHERE desafio=?", desafio);
    }

    @Override
    public void registrarAcceso(Long usuarioId, String equipo, String metodo, String lugar, boolean permitido) {
        jdbc.update("INSERT INTO Accesos (accesoUuid, usuarioId, equipo, metodo, lugar, permitido) VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), usuarioId, equipo, metodo, lugar, permitido);
    }

    @Override
    public List<Acceso> accesos(Long usuarioId) {
        return jdbc.query("SELECT * FROM Accesos WHERE usuarioId=? ORDER BY accesoId DESC LIMIT 200", new BeanPropertyRowMapper<>(Acceso.class), usuarioId);
    }
}
