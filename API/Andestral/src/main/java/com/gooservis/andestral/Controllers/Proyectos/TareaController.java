package com.gooservis.andestral.Controllers.Proyectos;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Proyectos.TareaActualizarParameters;
import com.gooservis.andestral.Parameters.Proyectos.TareaAgregarParameters;
import com.gooservis.andestral.Parameters.Proyectos.TareaIdParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.Proyectos.TareaService;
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
@RequestMapping("/api/proyectos/tareas")
public class TareaController {
    private final TareaService service;
    private final ContextoAutenticacionService contextoService;

    private final com.gooservis.andestral.Services.Agentes.AgenteService agentes;

    public TareaController(TareaService service, ContextoAutenticacionService contextoService, com.gooservis.andestral.Services.Agentes.AgenteService agentes) {
        this.agentes = agentes;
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
    public ResponseEntity<ApiResponse<?>> getById(@RequestBody(required = false) TareaIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.obtener(contexto, parametro == null ? null : parametro.getTareaId()), "Registro obtenido");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> add(@RequestBody(required = false) TareaAgregarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            var tarea = service.crear(contexto, parametro);
            agentes.coordinar(contexto, tarea.getProyectoId());
            return Respuestas.creado(tarea, "Registro creado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody(required = false) TareaActualizarParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.actualizar(contexto, parametro), "Registro actualizado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<?>> delete(@RequestBody(required = false) TareaIdParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(eliminado(contexto, parametro), "Registro eliminado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    private boolean eliminado(ContextoAutenticacion contexto, TareaIdParameters parametro) {
        service.eliminar(contexto, parametro == null ? null : parametro.getTareaId());
        return true;
    }

    @PostMapping("/trabajar")
    public ResponseEntity<ApiResponse<?>> trabajar(@RequestBody(required = false) com.gooservis.andestral.Parameters.Proyectos.TareaIdParameters parametro, HttpServletRequest request) {
        try {
            agentes.trabajar(contextoService.resolver(request), parametro == null ? null : parametro.getTareaId());
            return Respuestas.ok(true, "El agente empezó a trabajar");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
