package com.gooservis.andestral.Controllers.Motores;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Parameters.Motores.MotorParameters;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Services.Motores.MotorService;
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
@RequestMapping("/api/motores")
public class MotorController {
    private final MotorService service;
    private final ContextoAutenticacionService contextoService;

    public MotorController(MotorService service, ContextoAutenticacionService contextoService) {
        this.service = service;
        this.contextoService = contextoService;
    }

    @PostMapping("/getAll")
    public ResponseEntity<ApiResponse<?>> getAll(HttpServletRequest request) {
        try {
            return Respuestas.ok(service.listar(contextoService.resolver(request)), "Motores obtenidos");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody(required = false) MotorParameters parametro, HttpServletRequest request) {
        try {
            return Respuestas.ok(service.guardar(contextoService.resolver(request), parametro), "Motor guardado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<?>> delete(@RequestBody(required = false) MotorParameters parametro, HttpServletRequest request) {
        try {
            service.desconectar(contextoService.resolver(request), parametro == null ? null : parametro.getCodigo());
            return Respuestas.ok(true, "Motor desconectado");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }
}
