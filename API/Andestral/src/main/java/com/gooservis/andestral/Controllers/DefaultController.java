package com.gooservis.andestral.Controllers;

import com.gooservis.andestral.Parameters.Default.DefaultParameters.Add;
import com.gooservis.andestral.Parameters.Default.DefaultParameters.Id;
import com.gooservis.andestral.Parameters.Default.DefaultParameters.Update;
import com.gooservis.andestral.Parameters.Response.ApiResponse;
import com.gooservis.andestral.Parameters.Response.PaginationParameter;
import com.gooservis.andestral.Services.DefaultService;
import com.gooservis.andestral.Security.JwtContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/default")
public class DefaultController {
    private final DefaultService service;

    public DefaultController(DefaultService service) {
        this.service = service;
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> add(@RequestBody Add parametro, HttpServletRequest request) {
        try {
            return ResponseEntity.status(201).body(ApiResponse.success(
                    201, service.crear(parametro, actor(request)), "Default creado correctamente"));
        } catch (Exception error) {
            return error(error);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<?>> update(@RequestBody Update parametro, HttpServletRequest request) {
        try {
            Object resultado = service.actualizar(parametro, actor(request));
            return resultado == null ? noEncontrado()
                    : ResponseEntity.ok(ApiResponse.success(200, resultado, "Default actualizado correctamente"));
        } catch (Exception error) {
            return error(error);
        }
    }

    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<?>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(200, service.all(), "Default obtenidos correctamente"));
    }

    @PostMapping("/getAllPages")
    public ResponseEntity<ApiResponse<?>> getAllPages(@RequestBody PaginationParameter parametro) {
        return ResponseEntity.ok(ApiResponse.success(
                200,
                service.pages(
                        parametro == null ? null : parametro.getPage(),
                        parametro == null ? null : parametro.getSize()),
                "Default obtenidos correctamente"));
    }

    @PostMapping("/getById")
    public ResponseEntity<ApiResponse<?>> getById(@RequestBody Id parametro) {
        Object resultado = parametro == null ? null : service.id(parametro.getDefaultId());
        return resultado == null ? noEncontrado()
                : ResponseEntity.ok(ApiResponse.success(200, resultado, "Default obtenido correctamente"));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<?>> delete(@RequestBody Id parametro, HttpServletRequest request) {
        boolean eliminado = parametro != null && parametro.getDefaultId() != null
                && service.eliminar(parametro.getDefaultId(), actor(request));
        return eliminado ? ResponseEntity.ok(ApiResponse.success(200, null, "Default eliminado correctamente"))
                : noEncontrado();
    }

    private String actor(HttpServletRequest request) {
        return JwtContext.claim(request, "usuarioUuid").orElse("SISTEMA");
    }

    private ResponseEntity<ApiResponse<?>> noEncontrado() {
        return ResponseEntity.status(404).body(ApiResponse.error(404, "Default no encontrado"));
    }

    private ResponseEntity<ApiResponse<?>> error(Exception error) {
        return ResponseEntity.badRequest().body(ApiResponse.error(400, error.getMessage()));
    }
}
