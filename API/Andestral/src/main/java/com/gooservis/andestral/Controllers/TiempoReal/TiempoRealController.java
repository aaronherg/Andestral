package com.gooservis.andestral.Controllers.TiempoReal;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Services.Seguridad.ContextoAutenticacionService;
import com.gooservis.andestral.Services.TiempoReal.TiempoRealService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tiempoReal")
public class TiempoRealController {
    private final TiempoRealService service;
    private final ContextoAutenticacionService contextoService;

    public TiempoRealController(TiempoRealService service, ContextoAutenticacionService contextoService) {
        this.service = service;
        this.contextoService = contextoService;
    }

    @PostMapping("/credencial")
    public ResponseEntity<ApiResponse<?>> credencial(HttpServletRequest request) {
        try {
            return Respuestas.ok(service.credencial(contextoService.resolver(request)), "Credencial obtenida");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
