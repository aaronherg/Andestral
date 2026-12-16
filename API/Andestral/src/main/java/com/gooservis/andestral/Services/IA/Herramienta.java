package com.gooservis.andestral.Services.IA;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record Herramienta(String nombre, String descripcion, Map<String, String> campos, List<String> requeridos) {

    public static Herramienta de(String nombre, String descripcion, String... camposDescripcion) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (int i = 0; i + 1 < camposDescripcion.length; i += 2) campos.put(camposDescripcion[i], camposDescripcion[i + 1]);
        return new Herramienta(nombre, descripcion, campos, List.copyOf(campos.keySet()));
    }
}
