package com.gooservis.andestral.Controllers.Comunicaciones;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Comunicaciones.ReunionParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Services.Comunicaciones.ComunicacionService;
import com.gooservis.andestral.Services.Seguridad.ContextoAutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comunicaciones")
public class ComunicacionController {
    private final ComunicacionService service;
    private final ContextoAutenticacionService contextoService;

    private final com.gooservis.andestral.Services.Agentes.AgenteService agentes;

    private final com.gooservis.andestral.Services.Comunicaciones.EntranteService entrantes;

    public ComunicacionController(ComunicacionService service, ContextoAutenticacionService contextoService, com.gooservis.andestral.Services.Agentes.AgenteService agentes, com.gooservis.andestral.Services.Comunicaciones.EntranteService entrantes) {
        this.entrantes = entrantes;
        this.agentes = agentes;
        this.service = service;
        this.contextoService = contextoService;
    }

    @PostMapping("/reuniones/getAll")
    public ResponseEntity<ApiResponse<?>> reuniones(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.reuniones(contexto), "Reuniones obtenidas");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/reuniones/add")
    public ResponseEntity<ApiResponse<?>> agendar(@RequestBody(required = false) ReunionParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.agendar(contexto, parametro), "Reunión agendada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/reuniones/cerrar")
    public ResponseEntity<ApiResponse<?>> cerrar(@RequestBody(required = false) ReunionParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.cerrar(contexto, parametro), "Reunión cerrada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/reuniones/acuerdos")
    public ResponseEntity<ApiResponse<?>> acuerdo(@RequestBody(required = false) ReunionParameters parametro, HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.acordar(contexto, parametro), "Acuerdo anotado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/llamadas/add")
    public ResponseEntity<ApiResponse<?>> registrarLlamada(@RequestBody(required = false) com.gooservis.andestral.Parameters.Comunicaciones.LlamadaParameters parametro, HttpServletRequest request) {
        try {
            service.registrarLlamada(contextoService.resolver(request), parametro);
            agentes.coordinarDeMiembro(contextoService.resolver(request), parametro.getMiembroId());
            return Respuestas.creado(true, "Llamada registrada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/llamadas/getAll")
    public ResponseEntity<ApiResponse<?>> llamadas(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.llamadas(contexto), "Llamadas obtenidas");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/llamadas/entrante")
    public ResponseEntity<ApiResponse<?>> entrante(HttpServletRequest request) {
        try {
            return Respuestas.ok(entrantes.pendiente(contextoService.resolver(request)), "Llamada consultada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/llamadas/atender")
    public ResponseEntity<ApiResponse<?>> atender(HttpServletRequest request) {
        try {
            entrantes.atender(contextoService.resolver(request));
            return Respuestas.ok(true, "Llamada atendida");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
