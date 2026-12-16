package com.gooservis.andestral.Controllers.Equipo;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Equipo.MiembroActualizarParameters;
import com.gooservis.andestral.Parameters.Equipo.MiembroAgregarParameters;
import com.gooservis.andestral.Parameters.Equipo.MiembroIdParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.Equipo.MiembroService;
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
@RequestMapping("/api/equipo/miembros")
public class MiembroController {
    private final MiembroService service;
    private final ContextoAutenticacionService contextoService;

    private final com.gooservis.andestral.Componentes.Voces voces;

    public MiembroController(MiembroService service, ContextoAutenticacionService contextoService, com.gooservis.andestral.Componentes.Voces voces) {
        this.voces = voces;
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
    public ResponseEntity<ApiResponse<?>> getById(@RequestBody(required = false) MiembroIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.obtener(contexto, parametro == null ? null : parametro.getMiembroId()), "Registro obtenido");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> add(@RequestBody(required = false) MiembroAgregarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.creado(service.crear(contexto, parametro), "Registro creado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody(required = false) MiembroActualizarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.actualizar(contexto, parametro), "Registro actualizado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<?>> delete(@RequestBody(required = false) MiembroIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(eliminado(contexto, parametro), "Registro eliminado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    private boolean eliminado(ContextoAutenticacion contexto, MiembroIdParameters parametro) {
        service.eliminar(contexto, parametro == null ? null : parametro.getMiembroId());
        return true;
    }

    @PostMapping("/voces")
    public ResponseEntity<ApiResponse<?>> voces(HttpServletRequest request) {
        try {
            contextoService.resolver(request);
            return Respuestas.ok(voces.catalogo(), "Voces obtenidas");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
