package com.gooservis.andestral.DAO.Seguridad;

import com.gooservis.andestral.Models.Seguridad.Acceso;
import com.gooservis.andestral.Models.Seguridad.Sesion;
import com.gooservis.andestral.Models.Seguridad.Usuario;
import com.gooservis.andestral.Parameters.Seguridad.AutenticacionParameters;
import com.gooservis.andestral.Parameters.Seguridad.CuentaParameters;
import java.sql.Timestamp;
import java.util.List;

public interface AutenticacionDataSet {
    Long crearEmpresa(String nombre, String actor);

    Long crearUsuario(Long empresaId, AutenticacionParameters p, String claveHash, String uuid);

    Usuario porCorreo(String correo);

    Usuario porId(Long usuarioId);

    void intento(Long usuarioId, int intentos, Timestamp bloqueadoHasta);

    void actualizarPerfil(Long usuarioId, CuentaParameters p, String actor);

    void renombrarEmpresa(Long empresaId, String nombre);

    void actualizarClave(Long usuarioId, String claveHash);

    void actualizarDosFactores(Long usuarioId, boolean activo);

    void actualizarAjustes(Long usuarioId, String ajustes);

    void crearSesion(Long usuarioId, String jti, AutenticacionParameters p, String tokenHuella, String actor);

    Sesion sesionPorJti(String jti);

    Sesion sesionPorHuella(String tokenHuella);

    List<Sesion> sesiones(Long usuarioId);

    void tocarSesion(String jti);

    void cerrarSesion(Long usuarioId, Long sesionId);

    void cerrarOtras(Long usuarioId, String jti);

    void cerrarTodas(Long usuarioId);

    void guardarHuella(String jti, String tokenHuella);

    void crearCodigo(String correo, String proposito, String codigoHash, String desafio, Timestamp expira);

    String codigoVigente(String desafio, String proposito, String codigoHash);

    void usarCodigo(String desafio);

    void registrarAcceso(Long usuarioId, String equipo, String metodo, String lugar, boolean permitido);

    List<Acceso> accesos(Long usuarioId);
}
