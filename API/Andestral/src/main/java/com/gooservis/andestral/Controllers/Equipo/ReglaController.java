package com.gooservis.andestral.Controllers.Equipo;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Equipo.ReglaActualizarParameters;
import com.gooservis.andestral.Parameters.Equipo.ReglaAgregarParameters;
import com.gooservis.andestral.Parameters.Equipo.ReglaIdParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.Equipo.ReglaService;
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
@RequestMapping("/api/equipo/reglas")
public class ReglaController {
    private final ReglaService service;
    private final ContextoAutenticacionService contextoService;

    public ReglaController(ReglaService service, ContextoAutenticacionService contextoService) {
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
    public ResponseEntity<ApiResponse<?>> getById(@RequestBody(required = false) ReglaIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.obtener(contexto, parametro == null ? null : parametro.getReglaId()), "Registro obtenido");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> add(@RequestBody(required = false) ReglaAgregarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.creado(service.crear(contexto, parametro), "Registro creado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody(required = false) ReglaActualizarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.actualizar(contexto, parametro), "Registro actualizado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<?>> delete(@RequestBody(required = false) ReglaIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(eliminado(contexto, parametro), "Registro eliminado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    private boolean eliminado(ContextoAutenticacion contexto, ReglaIdParameters parametro) {
        service.eliminar(contexto, parametro == null ? null : parametro.getReglaId());
        return true;
    }
}
