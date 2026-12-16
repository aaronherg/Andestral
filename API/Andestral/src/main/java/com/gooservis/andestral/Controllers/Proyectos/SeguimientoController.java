package com.gooservis.andestral.Controllers.Proyectos;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Proyectos.SeguimientoParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Services.Proyectos.SeguimientoService;
import com.gooservis.andestral.Services.Seguridad.ContextoAutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/proyectos/seguimiento")
public class SeguimientoController {
    private final SeguimientoService service;
    private final ContextoAutenticacionService contextoService;

    private final com.gooservis.andestral.Services.Agentes.AgenteService agentes;

    public SeguimientoController(SeguimientoService service, ContextoAutenticacionService contextoService, com.gooservis.andestral.Services.Agentes.AgenteService agentes) {
        this.agentes = agentes;
        this.service = service;
        this.contextoService = contextoService;
    }

    @PostMapping("/actividad")
    public ResponseEntity<ApiResponse<?>> actividad(HttpServletRequest request) {
        try {
            return Respuestas.ok(agentes.actividad(contextoService.resolver(request)), "Actividad obtenida");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/estado")
    public ResponseEntity<ApiResponse<?>> estado(@RequestBody(required = false) SeguimientoParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            var tarea = service.cambiarEstado(contexto, parametro);
            agentes.coordinar(contexto, tarea.getProyectoId());
            return Respuestas.ok(tarea, "Estado actualizado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/pasos")
    public ResponseEntity<ApiResponse<?>> agregarPaso(@RequestBody(required = false) SeguimientoParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.agregarPaso(contexto, parametro), "Paso agregado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/pasos")
    public ResponseEntity<ApiResponse<?>> marcarPaso(@RequestBody(required = false) SeguimientoParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.marcarPaso(contexto, parametro), "Paso actualizado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/notas")
    public ResponseEntity<ApiResponse<?>> agregarNota(@RequestBody(required = false) SeguimientoParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.anotar(contexto, parametro), "Intervención anotada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/mensajes/getAll")
    public ResponseEntity<ApiResponse<?>> mensajes(@RequestBody(required = false) SeguimientoParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.mensajes(contexto, parametro), "Mensajes obtenidos");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/mensajes/add")
    public ResponseEntity<ApiResponse<?>> enviar(@RequestBody(required = false) SeguimientoParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            var mensajes = service.enviar(contexto, parametro);
            agentes.responderProyecto(contexto, parametro.getProyectoId(), parametro.getTexto());
            return Respuestas.ok(mensajes, "Mensaje enviado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/entregas/getAll")
    public ResponseEntity<ApiResponse<?>> entregas(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.entregas(contexto), "Entregas obtenidas");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/entregas")
    public ResponseEntity<ApiResponse<?>> resolver(@RequestBody(required = false) SeguimientoParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            var entrega = service.resolver(contexto, parametro);
            agentes.coordinar(contexto, entrega.getProyectoId());
            return Respuestas.ok(entrega, "Entrega resuelta");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
