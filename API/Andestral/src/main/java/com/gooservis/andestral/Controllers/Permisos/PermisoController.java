package com.gooservis.andestral.Controllers.Permisos;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Permisos.RespuestaParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Services.Permisos.PermisoService;
import com.gooservis.andestral.Services.Seguridad.ContextoAutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/permisos")
public class PermisoController {
    private final PermisoService service;
    private final ContextoAutenticacionService contextoService;

    private final com.gooservis.andestral.Services.Agentes.AgenteService agentes;

    public PermisoController(PermisoService service, ContextoAutenticacionService contextoService, com.gooservis.andestral.Services.Agentes.AgenteService agentes) {
        this.agentes = agentes;
        this.service = service;
        this.contextoService = contextoService;
    }

    @PutMapping("/autorizaciones/responder")
    public ResponseEntity<ApiResponse<?>> responder(@RequestBody(required = false) RespuestaParameters parametro, HttpServletRequest request) {
        try {
            var contextoActual = contextoService.resolver(request);
            var pedido = service.responder(contextoActual, parametro);
            agentes.coordinarDeMiembro(contextoActual, pedido.getMiembroId());
            return Respuestas.ok(pedido, "Respuesta registrada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/registros/getAll")
    public ResponseEntity<ApiResponse<?>> registros(HttpServletRequest request) {
        try {
            var contexto = contextoService.resolver(request);
            return Respuestas.ok(service.registros(contexto), "Historial obtenido");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
