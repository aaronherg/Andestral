package com.gooservis.andestral.Controllers.Permisos;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionActualizarParameters;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionAgregarParameters;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionIdParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.Permisos.AutorizacionService;
import com.gooservis.andestral.Services.Seguridad.ContextoAutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/permisos/autorizaciones")
public class AutorizacionController {
    private final AutorizacionService service;
    private final ContextoAutenticacionService contextoService;

    public AutorizacionController(AutorizacionService service, ContextoAutenticacionService contextoService) {
        this.service = service;
        this.contextoService = contextoService;
    }

    @PostMapping("/getAll")
    public ResponseEntity<ApiResponse<?>> getAll(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.listar(contexto), "Registros obtenidos");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/getById")
    public ResponseEntity<ApiResponse<?>> getById(@RequestBody(required = false) AutorizacionIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.obtener(contexto, parametro == null ? null : parametro.getAutorizacionId()), "Registro obtenido");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> add(@RequestBody(required = false) AutorizacionAgregarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.creado(service.crear(contexto, parametro), "Registro creado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody(required = false) AutorizacionActualizarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.actualizar(contexto, parametro), "Registro actualizado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<?>> delete(@RequestBody(required = false) AutorizacionIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(eliminado(contexto, parametro), "Registro eliminado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    private boolean eliminado(ContextoAutenticacion contexto, AutorizacionIdParameters parametro) {
        service.eliminar(contexto, parametro == null ? null : parametro.getAutorizacionId());
        return true;
    }
}
