package com.gooservis.andestral.Controllers.Conector;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Estaciones.OrdenResultadoParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Services.Conector.OrdenesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conector")
public class ConectorController {
    private static final String TOKEN = "X-Estacion-Token";
    private final OrdenesService service;

    public ConectorController(OrdenesService service) {
        this.service = service;
    }

    @PostMapping("/ordenes")
    public ResponseEntity<ApiResponse<?>> ordenes(@RequestHeader(value = TOKEN, required = false) String token) {
        try {
            return Respuestas.ok(service.recoger(token), "Órdenes obtenidas");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/parcial")
    public ResponseEntity<ApiResponse<?>> parcial(@RequestHeader(value = TOKEN, required = false) String token,
                                                  @RequestBody(required = false) OrdenResultadoParameters parametro) {
        try {
            if (parametro == null) throw new IllegalArgumentException("Faltan los datos");
            String texto = parametro.getDatos() == null ? "" : String.valueOf(parametro.getDatos().getOrDefault("texto", ""));
            return Respuestas.ok(java.util.Map.of("vigente", service.parcial(token, parametro.getOrdenId(), texto)), "Recibido");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/resultado")
    public ResponseEntity<ApiResponse<?>> resultado(@RequestHeader(value = TOKEN, required = false) String token,
                                                    @RequestBody(required = false) OrdenResultadoParameters parametro) {
        try {
            if (parametro == null) throw new IllegalArgumentException("Faltan los datos del resultado");
            service.resultado(token, parametro.getOrdenId(), Boolean.TRUE.equals(parametro.getCorrecto()), parametro.getDatos());
            return Respuestas.ok(true, "Resultado recibido");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/proyectos")
    public ResponseEntity<ApiResponse<?>> proyectos(@RequestHeader(value = TOKEN, required = false) String token) {
        try {
            return Respuestas.ok(service.proyectos(token), "Proyectos obtenidos");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/credencial")
    public ResponseEntity<ApiResponse<?>> credencial(@RequestHeader(value = TOKEN, required = false) String token) {
        try {
            return Respuestas.ok(service.credencial(token), "Credencial obtenida");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
