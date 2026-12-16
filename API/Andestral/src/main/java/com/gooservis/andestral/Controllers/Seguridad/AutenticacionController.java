package com.gooservis.andestral.Controllers.Seguridad;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Parameters.Seguridad.AutenticacionParameters;
import com.gooservis.andestral.Services.Seguridad.AutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seguridad/autenticacion")
public class AutenticacionController {
    private final AutenticacionService service;

    public AutenticacionController(AutenticacionService service) {
        this.service = service;
    }

    @PostMapping("/registro")
    public ResponseEntity<ApiResponse<?>> registro(@RequestBody(required = false) AutenticacionParameters parametro, HttpServletRequest request) {
        try {
            completar(parametro, request);
            return Respuestas.ok(service.registrar(parametro), "Te enviamos un código de verificación");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/confirmarRegistro")
    public ResponseEntity<ApiResponse<?>> confirmarRegistro(@RequestBody(required = false) AutenticacionParameters parametro, HttpServletRequest request) {
        try {
            completar(parametro, request);
            return Respuestas.creado(service.confirmarRegistro(parametro), "Cuenta creada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody(required = false) AutenticacionParameters parametro, HttpServletRequest request) {
        try {
            completar(parametro, request);
            return Respuestas.ok(service.iniciar(parametro), "Autenticación realizada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/dosFactores")
    public ResponseEntity<ApiResponse<?>> dosFactores(@RequestBody(required = false) AutenticacionParameters parametro, HttpServletRequest request) {
        try {
            completar(parametro, request);
            return Respuestas.ok(service.confirmarDosFactores(parametro), "Acceso confirmado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/huella")
    public ResponseEntity<ApiResponse<?>> huella(@RequestBody(required = false) AutenticacionParameters parametro, HttpServletRequest request) {
        try {
            completar(parametro, request);
            return Respuestas.ok(service.iniciarHuella(parametro), "Acceso con huella");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/recuperar")
    public ResponseEntity<ApiResponse<?>> recuperar(@RequestBody(required = false) AutenticacionParameters parametro, HttpServletRequest request) {
        try {
            completar(parametro, request);
            return Respuestas.ok(service.recuperar(parametro), "Si el correo existe, enviamos un código");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/validarRecuperacion")
    public ResponseEntity<ApiResponse<?>> validarRecuperacion(@RequestBody(required = false) AutenticacionParameters parametro, HttpServletRequest request) {
        try {
            completar(parametro, request);
            return validado(parametro);
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/restablecer")
    public ResponseEntity<ApiResponse<?>> restablecer(@RequestBody(required = false) AutenticacionParameters parametro, HttpServletRequest request) {
        try {
            completar(parametro, request);
            return restablecido(parametro);
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    private ResponseEntity<ApiResponse<?>> validado(AutenticacionParameters parametro) {
        service.validarRecuperacion(parametro);
        return Respuestas.ok(true, "Código correcto");
    }

    private ResponseEntity<ApiResponse<?>> restablecido(AutenticacionParameters parametro) {
        service.restablecer(parametro);
        return Respuestas.ok(true, "Contraseña actualizada");
    }

    private void completar(AutenticacionParameters parametro, HttpServletRequest request) {
        if (parametro == null) return;
        String reenviada = request.getHeader("X-Forwarded-For");
        parametro.setIp(reenviada == null || reenviada.isBlank() ? request.getRemoteAddr() : reenviada.split(",")[0].trim());
    }
}
