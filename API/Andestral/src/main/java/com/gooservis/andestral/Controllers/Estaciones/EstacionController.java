package com.gooservis.andestral.Controllers.Estaciones;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Estaciones.EstacionActualizarParameters;
import com.gooservis.andestral.Parameters.Estaciones.EstacionAgregarParameters;
import com.gooservis.andestral.Parameters.Estaciones.EstacionIdParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.Estaciones.EstacionService;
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
@RequestMapping("/api/estaciones")
public class EstacionController {
    private final EstacionService service;
    private final ContextoAutenticacionService contextoService;

    public EstacionController(EstacionService service, ContextoAutenticacionService contextoService) {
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
    public ResponseEntity<ApiResponse<?>> getById(@RequestBody(required = false) EstacionIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.obtener(contexto, parametro == null ? null : parametro.getEstacionId()), "Registro obtenido");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> add(@RequestBody(required = false) EstacionAgregarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.creado(service.crear(contexto, parametro), "Registro creado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody(required = false) EstacionActualizarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.actualizar(contexto, parametro), "Registro actualizado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<?>> delete(@RequestBody(required = false) EstacionIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(eliminado(contexto, parametro), "Registro eliminado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    private boolean eliminado(ContextoAutenticacion contexto, EstacionIdParameters parametro) {
        service.eliminar(contexto, parametro == null ? null : parametro.getEstacionId());
        return true;
    }
}
