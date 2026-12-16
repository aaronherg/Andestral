package com.gooservis.andestral.Services.Seguridad;

import com.gooservis.andestral.Componentes.Correo.CorreoService;
import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.DAO.Seguridad.AutenticacionDataSet;
import com.gooservis.andestral.Models.Seguridad.Acceso;
import com.gooservis.andestral.Models.Seguridad.Sesion;
import com.gooservis.andestral.Models.Seguridad.Usuario;
import com.gooservis.andestral.Parameters.Seguridad.AutenticacionParameters;
import com.gooservis.andestral.Parameters.Seguridad.CuentaParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Componentes.Correo.PlantillaCorreo;
import com.gooservis.andestral.Security.JwtService;
import com.gooservis.andestral.Services.General.EmpresaInicialService;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacionServiceImpl implements AutenticacionService {
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$");
    private static final Pattern CLAVE = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).{8,72}$");
    private final AutenticacionDataSet datos;
    private final JwtService jwtService;
    private final CorreoService correo;
    private final EmpresaInicialService inicial;
    private final BCryptPasswordEncoder cifrado = new BCryptPasswordEncoder();
    private final SecureRandom azar = new SecureRandom();

    public AutenticacionServiceImpl(AutenticacionDataSet datos, JwtService jwtService, CorreoService correo, EmpresaInicialService inicial) {
        this.datos = datos;
        this.jwtService = jwtService;
        this.correo = correo;
        this.inicial = inicial;
    }

    @Override
    @Transactional
    public Map<String, Object> registrar(AutenticacionParameters p) {
        requerir(p);
        p.setCorreo(normalizarCorreo(p.getCorreo()));
        p.setNombres(Texto.limpio(p.getNombres()));
        p.setApellidos(Texto.limpio(p.getApellidos()));
        if (p.getNombres().isEmpty() || p.getApellidos().isEmpty()) throw new IllegalArgumentException("Escribe tus nombres y apellidos.");
        validarClave(p.getContrasena());
        if (datos.porCorreo(p.getCorreo()) != null) throw new IllegalArgumentException("Ese correo ya tiene una cuenta.");
        return codigo(p.getCorreo(), "Registro", "Verifica tu correo");
    }

    @Override
    @Transactional
    public Map<String, Object> confirmarRegistro(AutenticacionParameters p) {
        requerir(p);
        p.setCorreo(normalizarCorreo(p.getCorreo()));
        String verificado = verificar(p, "Registro");
        if (!verificado.equals(p.getCorreo())) throw new IllegalArgumentException("El código no corresponde a este correo.");
        validarClave(p.getContrasena());
        if (datos.porCorreo(p.getCorreo()) != null) throw new IllegalArgumentException("Ese correo ya tiene una cuenta.");
        String uuid = UUID.randomUUID().toString();
        String empresa = Texto.limpio(p.getEmpresa()).isEmpty() ? "Mi empresa" : Texto.limpio(p.getEmpresa());
        Long empresaId = datos.crearEmpresa(empresa, uuid);
        p.setPais(Texto.limpio(p.getPais()).isEmpty() ? "DO" : p.getPais());
        p.setPrefijo(Texto.limpio(p.getPrefijo()).isEmpty() ? "+1" : p.getPrefijo());
        p.setTelefono(Texto.limpio(p.getTelefono()));
        Long usuarioId = datos.crearUsuario(empresaId, p, cifrado.encode(p.getContrasena()), uuid);
        inicial.preparar(empresaId, uuid);
        correo.avisar(p.getCorreo(), "Te damos la bienvenida", PlantillaCorreo.bienvenida(p.getNombres()));
        return abrirSesion(datos.porId(usuarioId), p, "Contraseña y código", null);
    }

    @Override
    public Map<String, Object> iniciar(AutenticacionParameters p) {
        requerir(p);
        Usuario usuario = datos.porCorreo(normalizarCorreo(p.getCorreo()));
        if (usuario == null) throw new SecurityException("Correo o contraseña incorrectos.");
        if (usuario.getBloqueadoHasta() != null && usuario.getBloqueadoHasta().toInstant().isAfter(Instant.now())) {
            throw new SecurityException("La cuenta está bloqueada por varios intentos fallidos. Espera unos minutos.");
        }
        if (p.getContrasena() == null || !cifrado.matches(p.getContrasena(), usuario.getClaveHash())) {
            int intentos = usuario.getIntentos() == null ? 1 : usuario.getIntentos() + 1;
            datos.intento(usuario.getUsuarioId(), intentos >= 5 ? 0 : intentos, intentos >= 5 ? Timestamp.from(Instant.now().plusSeconds(300)) : null);
            datos.registrarAcceso(usuario.getUsuarioId(), Texto.limpio(p.getDispositivo()), "Contraseña", Texto.limpio(p.getIp()), false);
            throw new SecurityException("Correo o contraseña incorrectos.");
        }
        datos.intento(usuario.getUsuarioId(), 0, null);
        if (Boolean.TRUE.equals(usuario.getDosFactores())) {
            Map<String, Object> desafio = codigo(usuario.getCorreo(), "Ingreso", "Confirma tu acceso");
            return Map.of("requiereDosFactores", true, "desafio", desafio.get("desafio"));
        }
        return abrirSesion(usuario, p, "Contraseña", null);
    }

    @Override
    public Map<String, Object> confirmarDosFactores(AutenticacionParameters p) {
        requerir(p);
        Usuario usuario = datos.porCorreo(verificar(p, "Ingreso"));
        if (usuario == null) throw new SecurityException("El usuario no está activo");
        return abrirSesion(usuario, p, "Contraseña y código", null);
    }

    @Override
    @Transactional
    public Map<String, Object> iniciarHuella(AutenticacionParameters p) {
        requerir(p);
        if (Texto.limpio(p.getTokenHuella()).isEmpty()) throw new SecurityException("Este equipo no tiene la huella activada.");
        Sesion anterior = datos.sesionPorHuella(Texto.huella(p.getTokenHuella()));
        Usuario usuario = anterior == null ? null : datos.porId(anterior.getUsuarioId());
        if (usuario == null) throw new SecurityException("La huella ya no es válida. Entra con tu contraseña.");
        datos.cerrarSesion(usuario.getUsuarioId(), anterior.getSesionId());
        return abrirSesion(usuario, p, "Huella", Texto.huella(p.getTokenHuella()));
    }

    @Override
    public Map<String, Object> recuperar(AutenticacionParameters p) {
        requerir(p);
        String direccion = normalizarCorreo(p.getCorreo());
        if (datos.porCorreo(direccion) == null) return Map.of("desafio", UUID.randomUUID().toString());
        return codigo(direccion, "Recuperar", "Recupera tu cuenta");
    }

    @Override
    public void validarRecuperacion(AutenticacionParameters p) {
        requerir(p);
        if (datos.codigoVigente(Texto.limpio(p.getDesafio()), "Recuperar", Texto.huella(Texto.limpio(p.getCodigo()))) == null) {
            throw new IllegalArgumentException("Código incorrecto o vencido.");
        }
    }

    @Override
    @Transactional
    public void restablecer(AutenticacionParameters p) {
        requerir(p);
        validarClave(p.getNuevaContrasena());
        Usuario usuario = datos.porCorreo(verificar(p, "Recuperar"));
        if (usuario == null) throw new IllegalArgumentException("El usuario no está activo");
        datos.actualizarClave(usuario.getUsuarioId(), cifrado.encode(p.getNuevaContrasena()));
        datos.cerrarTodas(usuario.getUsuarioId());
        correo.avisar(usuario.getCorreo(), "Tu contraseña cambió", PlantillaCorreo.aviso("Seguridad", "Tu contraseña cambió",
                "Restableciste la contraseña de tu cuenta y cerramos todas las sesiones.", "Si no fuiste tú, vuelve a recuperarla cuanto antes."));
    }

    @Override
    public Usuario perfil(ContextoAutenticacion contexto) {
        return datos.porId(contexto.usuarioId());
    }

    @Override
    @Transactional
    public Usuario actualizarPerfil(ContextoAutenticacion contexto, CuentaParameters p) {
        if (p == null || Texto.limpio(p.getNombres()).isEmpty() || Texto.limpio(p.getApellidos()).isEmpty()) {
            throw new IllegalArgumentException("Los nombres y apellidos son obligatorios.");
        }
        p.setCorreo(normalizarCorreo(p.getCorreo()));
        Usuario otro = datos.porCorreo(p.getCorreo());
        if (otro != null && !otro.getUsuarioId().equals(contexto.usuarioId())) throw new IllegalArgumentException("Ese correo ya lo usa otra cuenta.");
        p.setNombres(p.getNombres().trim());
        p.setApellidos(p.getApellidos().trim());
        p.setDocumento(Texto.limpio(p.getDocumento()));
        p.setPais(Texto.limpio(p.getPais()).isEmpty() ? "DO" : p.getPais());
        p.setPrefijo(Texto.limpio(p.getPrefijo()).isEmpty() ? "+1" : p.getPrefijo());
        p.setTelefono(Texto.limpio(p.getTelefono()));
        p.setDireccion(Texto.limpio(p.getDireccion()));
        p.setWhatsapp(!Boolean.FALSE.equals(p.getWhatsapp()));
        datos.actualizarPerfil(contexto.usuarioId(), p, contexto.usuarioUuid());
        if (!Texto.limpio(p.getEmpresa()).isEmpty()) datos.renombrarEmpresa(contexto.empresaId(), p.getEmpresa().trim());
        return datos.porId(contexto.usuarioId());
    }

    @Override
    @Transactional
    public void cambiarClave(ContextoAutenticacion contexto, CuentaParameters p) {
        Usuario usuario = datos.porId(contexto.usuarioId());
        if (p == null || p.getContrasenaActual() == null || !cifrado.matches(p.getContrasenaActual(), usuario.getClaveHash())) {
            throw new IllegalArgumentException("La contraseña actual no es correcta.");
        }
        validarClave(p.getNuevaContrasena());
        datos.actualizarClave(usuario.getUsuarioId(), cifrado.encode(p.getNuevaContrasena()));
        datos.cerrarOtras(usuario.getUsuarioId(), contexto.tokenJti());
        correo.avisar(usuario.getCorreo(), "Tu contraseña cambió", PlantillaCorreo.aviso("Seguridad", "Tu contraseña cambió",
                "La contraseña de tu cuenta se actualizó y cerramos las demás sesiones.", "Si no fuiste tú, recupera tu cuenta desde el inicio de sesión."));
    }

    @Override
    public Map<String, Object> pedirCodigoDosFactores(ContextoAutenticacion contexto) {
        return codigo(datos.porId(contexto.usuarioId()).getCorreo(), "DosPasos", "Verificación en dos pasos");
    }

    @Override
    @Transactional
    public Usuario dosFactores(ContextoAutenticacion contexto, CuentaParameters p, String desafio) {
        if (p == null || p.getActivo() == null) throw new IllegalArgumentException("Indica si se activa o se desactiva.");
        AutenticacionParameters verificacion = new AutenticacionParameters();
        verificacion.setDesafio(desafio);
        verificacion.setCodigo(p.getCodigo());
        if (!verificar(verificacion, "DosPasos").equals(datos.porId(contexto.usuarioId()).getCorreo())) {
            throw new IllegalArgumentException("El código no corresponde a tu cuenta.");
        }
        datos.actualizarDosFactores(contexto.usuarioId(), p.getActivo());
        return datos.porId(contexto.usuarioId());
    }

    @Override
    public String activarHuella(ContextoAutenticacion contexto) {
        byte[] bytes = new byte[32];
        azar.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        datos.guardarHuella(contexto.tokenJti(), Texto.huella(token));
        return token;
    }

    @Override
    public void desactivarHuella(ContextoAutenticacion contexto) {
        datos.guardarHuella(contexto.tokenJti(), null);
    }

    @Override
    public List<Sesion> sesiones(ContextoAutenticacion contexto) {
        List<Sesion> lista = datos.sesiones(contexto.usuarioId());
        lista.forEach(s -> s.setActual(s.getJti().equals(contexto.tokenJti())));
        return lista;
    }

    @Override
    public void cerrarSesion(ContextoAutenticacion contexto, Long sesionId) {
        if (sesionId == null) throw new IllegalArgumentException("sesionId es requerido");
        datos.cerrarSesion(contexto.usuarioId(), sesionId);
    }

    @Override
    public void cerrarOtras(ContextoAutenticacion contexto) {
        datos.cerrarOtras(contexto.usuarioId(), contexto.tokenJti());
    }

    @Override
    public void salir(ContextoAutenticacion contexto) {
        Sesion actual = datos.sesionPorJti(contexto.tokenJti());
        if (actual != null && actual.getTokenHuella() == null) datos.cerrarSesion(contexto.usuarioId(), actual.getSesionId());
    }

    @Override
    public List<Acceso> accesos(ContextoAutenticacion contexto) {
        return datos.accesos(contexto.usuarioId());
    }

    @Override
    public String ajustes(ContextoAutenticacion contexto) {
        return datos.porId(contexto.usuarioId()).getAjustes();
    }

    @Override
    public void guardarAjustes(ContextoAutenticacion contexto, String ajustes) {
        if (ajustes == null || ajustes.length() > 20000) throw new IllegalArgumentException("Los ajustes no son válidos.");
        datos.actualizarAjustes(contexto.usuarioId(), ajustes);
    }

    private Map<String, Object> abrirSesion(Usuario usuario, AutenticacionParameters p, String metodo, String huella) {
        p.setDispositivo(Texto.limpio(p.getDispositivo()).isEmpty() ? "Dispositivo" : Texto.limpio(p.getDispositivo()));
        p.setPlataforma(Texto.limpio(p.getPlataforma()));
        p.setIp(Texto.limpio(p.getIp()));
        String jti = UUID.randomUUID().toString();
        String token = jwtService.generarJwt(usuario.getUsuarioUuid(), Map.of("usuarioId", usuario.getUsuarioId(), "empresaId", usuario.getEmpresaId()), jti);
        datos.crearSesion(usuario.getUsuarioId(), jti, p, huella, usuario.getUsuarioUuid());
        datos.registrarAcceso(usuario.getUsuarioId(), Texto.limpio(p.getDispositivo()), metodo, Texto.limpio(p.getIp()), true);
        return Map.of("token", token, "usuario", usuario);
    }

    private Map<String, Object> codigo(String direccion, String proposito, String asunto) {
        String codigo = String.format("%06d", azar.nextInt(1_000_000));
        String desafio = UUID.randomUUID().toString();
        datos.crearCodigo(direccion, proposito, Texto.huella(codigo), desafio, Timestamp.from(Instant.now().plusSeconds(600)));
        correo.enviarCodigo(direccion, asunto, codigo);
        return Map.of("desafio", desafio);
    }

    private String verificar(AutenticacionParameters p, String proposito) {
        String direccion = datos.codigoVigente(Texto.limpio(p.getDesafio()), proposito, Texto.huella(Texto.limpio(p.getCodigo())));
        if (direccion == null) throw new IllegalArgumentException("Código incorrecto o vencido.");
        datos.usarCodigo(p.getDesafio());
        return direccion;
    }

    private void requerir(AutenticacionParameters p) {
        if (p == null) throw new IllegalArgumentException("Faltan los datos de la solicitud");
    }

    private String normalizarCorreo(String valor) {
        String direccion = Texto.limpio(valor).toLowerCase();
        if (!CORREO.matcher(direccion).matches() || direccion.length() > 150) throw new IllegalArgumentException("Escribe un correo válido.");
        return direccion;
    }

    private void validarClave(String clave) {
        if (clave == null || !CLAVE.matcher(clave).matches()) {
            throw new IllegalArgumentException("La contraseña debe tener 8 caracteres o más, con mayúscula, minúscula, número y un carácter especial.");
        }
    }
}
