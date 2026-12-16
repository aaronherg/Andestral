package com.gooservis.andestral.Controllers.Seguridad;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Parameters.Seguridad.CuentaParameters;
import com.gooservis.andestral.Services.Seguridad.AutenticacionService;
import com.gooservis.andestral.Services.Seguridad.ContextoAutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seguridad/cuenta")
public class CuentaController {
    private final AutenticacionService service;
    private final ContextoAutenticacionService contextoService;

    public CuentaController(AutenticacionService service, ContextoAutenticacionService contextoService) {
        this.service = service;
        this.contextoService = contextoService;
    }

    @PostMapping("/perfil")
    public ResponseEntity<ApiResponse<?>> perfil(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.perfil(contexto), "Perfil obtenido");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/perfil")
    public ResponseEntity<ApiResponse<?>> actualizarPerfil(@RequestBody(required = false) CuentaParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.actualizarPerfil(contexto, parametro), "Perfil actualizado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/clave")
    public ResponseEntity<ApiResponse<?>> clave(@RequestBody(required = false) CuentaParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            service.cambiarClave(contexto, parametro);
            return Respuestas.ok(true, "Contraseña actualizada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/dosFactores/codigo")
    public ResponseEntity<ApiResponse<?>> dosFactores_codigo(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.pedirCodigoDosFactores(contexto), "Te enviamos un código");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/dosFactores")
    public ResponseEntity<ApiResponse<?>> dosFactores(@RequestBody(required = false) CuentaParameters parametro, @RequestHeader(value = "X-Desafio", required = false) String desafio, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.dosFactores(contexto, parametro, desafio), "Verificación actualizada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/huella")
    public ResponseEntity<ApiResponse<?>> huella(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(java.util.Map.of("tokenHuella", service.activarHuella(contexto)), "Huella activada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @DeleteMapping("/huella")
    public ResponseEntity<ApiResponse<?>> desactivarHuella(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            service.desactivarHuella(contexto);
            return Respuestas.ok(true, "Huella desactivada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/sesiones")
    public ResponseEntity<ApiResponse<?>> sesiones(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.sesiones(contexto), "Sesiones obtenidas");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @DeleteMapping("/sesiones")
    public ResponseEntity<ApiResponse<?>> cerrarSesion(@RequestBody(required = false) CuentaParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            service.cerrarSesion(contexto, parametro == null ? null : parametro.getSesionId());
            return Respuestas.ok(true, "Sesión cerrada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @DeleteMapping("/sesiones/otras")
    public ResponseEntity<ApiResponse<?>> sesiones_otras(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            service.cerrarOtras(contexto);
            return Respuestas.ok(true, "Sesiones cerradas");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/salir")
    public ResponseEntity<ApiResponse<?>> salir(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            service.salir(contexto);
            return Respuestas.ok(true, "Sesión finalizada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/accesos")
    public ResponseEntity<ApiResponse<?>> accesos(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.accesos(contexto), "Accesos obtenidos");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/ajustes")
    public ResponseEntity<ApiResponse<?>> ajustes(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.ajustes(contexto), "Ajustes obtenidos");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/ajustes")
    public ResponseEntity<ApiResponse<?>> guardarAjustes(@RequestBody(required = false) CuentaParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            service.guardarAjustes(contexto, parametro == null ? null : parametro.getAjustes());
            return Respuestas.ok(true, "Ajustes guardados");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
