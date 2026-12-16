package com.gooservis.sandestral;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Configuracion {
    public static class Datos {
        public String servidor = "http://localhost:8086";
        public String token = "";
        public String nombre = "";
        public boolean comandos = false;
        public Map<String, String> carpetas = new LinkedHashMap<>();
    }

    private static final ObjectMapper JSON = new ObjectMapper();
    private final Path archivo = carpeta().resolve("sandestral.json");
    private Datos datos = new Datos();

    public Configuracion() {
        try {
            if (Files.isRegularFile(archivo)) datos = JSON.readValue(archivo.toFile(), Datos.class);
        } catch (IOException error) {
            datos = new Datos();
        }
    }

    public static Path carpeta() {
        String propia = System.getProperty("sandestral.datos");
        Path ruta = propia == null ? Path.of(System.getProperty("user.home"), ".andestral") : Path.of(propia);
        try {
            Files.createDirectories(ruta);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        return ruta;
    }

    public synchronized Datos datos() {
        return datos;
    }

    public synchronized boolean vinculado() {
        return !datos.token.isBlank();
    }

    public synchronized void guardar() {
        try {
            JSON.writerWithDefaultPrettyPrinter().writeValue(archivo.toFile(), datos);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }
}
