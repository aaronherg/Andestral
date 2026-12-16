package com.gooservis.andestral.Controllers.Estaciones;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Estaciones.VinculoParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Services.Estaciones.VinculoService;
import com.gooservis.andestral.Services.Seguridad.ContextoAutenticacionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VinculoController {
    private final VinculoService service;
    private final ContextoAutenticacionService contextoService;

    public VinculoController(VinculoService service, ContextoAutenticacionService contextoService) {
        this.service = service;
        this.contextoService = contextoService;
    }

    @PostMapping("/api/estaciones/codigo")
    public ResponseEntity<ApiResponse<?>> codigo(HttpServletRequest request) {
        try {
            return Respuestas.ok(service.generarCodigo(contextoService.resolver(request)), "Código generado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/api/estaciones/proyectos")
    public ResponseEntity<ApiResponse<?>> proyectos(@RequestBody(required = false) VinculoParameters parametro, HttpServletRequest request) {
        try {
            service.asignar(contextoService.resolver(request), parametro == null ? null : parametro.getEstacionId(), parametro == null ? null : parametro.getProyectos());
            return Respuestas.ok(true, "Proyectos asignados");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/api/conector/vincular")
    public ResponseEntity<ApiResponse<?>> vincular(@RequestBody(required = false) VinculoParameters p) {
        try {
            if (p == null) throw new IllegalArgumentException("Faltan datos del equipo");
            return Respuestas.creado(service.vincular(p.getCodigo(), p.getNombre(), p.getSistema(), p.getMotores()), "Equipo vinculado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
