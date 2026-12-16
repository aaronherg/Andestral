package com.gooservis.andestral.Componentes;

import com.gooservis.andestral.Parameters.Response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;

public final class Respuestas {
    private static final Logger LOG = LoggerFactory.getLogger(Respuestas.class);

    private Respuestas() {
    }

    public static ResponseEntity<ApiResponse<?>> ok(Object datos, String mensaje) {
        return ResponseEntity.ok(ApiResponse.success(200, datos, mensaje));
    }

    public static ResponseEntity<ApiResponse<?>> creado(Object datos, String mensaje) {
        return ResponseEntity.status(201).body(ApiResponse.success(201, datos, mensaje));
    }

    public static ResponseEntity<ApiResponse<?>> error(Exception error) {
        String mensaje = error.getMessage() == null || error.getMessage().isBlank() ? "Solicitud no válida" : error.getMessage();
        if (error instanceof SecurityException) return ResponseEntity.status(403).body(ApiResponse.error(403, mensaje));
        if (error instanceof DataAccessException || error instanceof NullPointerException) {
            LOG.error("Error inesperado", error);
            return ResponseEntity.status(500).body(ApiResponse.error(500, "Ocurrió un error inesperado"));
        }
        if (error instanceof IllegalStateException) {
            LOG.error("Operación fallida", error);
            return ResponseEntity.status(500).body(ApiResponse.error(500, mensaje));
        }
        return ResponseEntity.badRequest().body(ApiResponse.error(400, mensaje));
    }
}
