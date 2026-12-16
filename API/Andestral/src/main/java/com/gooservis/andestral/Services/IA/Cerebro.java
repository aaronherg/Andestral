package com.gooservis.andestral.Services.IA;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public interface Cerebro {

    record Turno(boolean delAgente, String texto) {
    }

    record Encargo(String clave, String modelo, String esfuerzo, String sistema, List<Turno> historial, List<Herramienta> herramientas, boolean web) {
    }

    record Uso(String id, String nombre, Map<String, Object> datos) {
    }

    record Resultado(String id, String contenido, boolean error) {
    }

    record Respuesta(String texto, List<Uso> usos, double costo, boolean pausa) {
    }

    Respuesta responder(Consumer<String> fragmento);

    void resultados(List<Resultado> resultados);
}
