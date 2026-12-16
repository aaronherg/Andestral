package com.gooservis.andestral.Services.IA;

import com.gooservis.andestral.Services.Conector.OrdenesService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class CerebroPlan implements Cerebro {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String MARCA = "@@";
    private final Encargo encargo;
    private final String motor;
    private final Long empresaId;
    private final Long estacionId;
    private final OrdenesService ordenes;
    private final StringBuilder conversacion = new StringBuilder();

    public CerebroPlan(String motor, Encargo encargo, Long empresaId, Long estacionId, OrdenesService ordenes) {
        this.motor = motor;
        this.encargo = encargo;
        this.empresaId = empresaId;
        this.estacionId = estacionId;
        this.ordenes = ordenes;
        encargo.historial().forEach(t -> conversacion.append(t.delAgente() ? "Tú: " : "Mensaje: ").append(t.texto()).append('\n'));
    }

    private String sistema() {
        StringBuilder sistema = new StringBuilder(encargo.sistema())
                .append("\nResponde solo con tu siguiente intervención, sin repetir la conversación ni escribir \"Tú:\".");
        if (encargo.herramientas().isEmpty()) return sistema.toString();
        sistema.append("\nPara actuar escribe, en una línea aparte, ").append(MARCA)
                .append(" seguido de un JSON así: ").append(MARCA)
                .append("{\"herramienta\":\"nombre\",\"datos\":{\"campo\":\"valor\"}}. Puedes escribir varias líneas así. "
                        + "Después de la última no escribas nada más: recibirás el resultado y entonces contestas. Herramientas:");
        for (Herramienta h : encargo.herramientas()) {
            sistema.append("\n- ").append(h.nombre()).append(": ").append(h.descripcion()).append(" Campos: ");
            sistema.append(String.join("; ", h.campos().entrySet().stream().map(c -> c.getKey() + " (" + c.getValue() + ")").toList()));
        }
        return sistema.toString();
    }

    @Override
    public Respuesta responder(Consumer<String> fragmento) {
        Filtro filtro = new Filtro(fragmento);
        Map<String, Object> datos = Map.of("motor", motor, "modelo", encargo.modelo(), "esfuerzo", encargo.esfuerzo(),
                "sistema", sistema(), "conversacion", conversacion.toString(), "web", encargo.web());
        Map<String, Object> resultado = ordenes.ejecutar(empresaId, estacionId, "pensar", datos, 300, filtro::recibir);
        String completo = String.valueOf(resultado.getOrDefault("texto", ""));
        filtro.terminar(completo);
        StringBuilder visible = new StringBuilder();
        List<Uso> usos = new ArrayList<>();
        for (String linea : completo.split("\n")) {
            Uso uso = leer(linea);
            if (uso == null) visible.append(linea).append('\n');
            else usos.add(uso);
        }
        conversacion.append("Tú: ").append(completo.strip()).append('\n');
        return new Respuesta(visible.toString().strip(), usos, 0, false);
    }

    @SuppressWarnings("unchecked")
    private Uso leer(String linea) {
        String limpia = linea.strip();
        int marca = limpia.indexOf(MARCA);
        int llave = limpia.indexOf('{');
        if (marca < 0 || llave < marca) return null;
        try {
            JsonNode nodo = JSON.readTree(limpia.substring(llave, limpia.lastIndexOf('}') + 1));
            String nombre = nodo.path("herramienta").asString("");
            if (nombre.isEmpty()) return null;
            return new Uso(UUID.randomUUID().toString(), nombre, JSON.convertValue(nodo.path("datos"), Map.class));
        } catch (Exception error) {
            return null;
        }
    }

    @Override
    public void resultados(List<Resultado> resultados) {
        resultados.forEach(r -> conversacion.append(r.error() ? "Resultado (falló): " : "Resultado: ").append(r.contenido()).append('\n'));
    }

    private static final class Filtro {
        private final Consumer<String> destino;
        private final StringBuilder recibido = new StringBuilder();
        private int enviado;
        private boolean cerrado;

        private Filtro(Consumer<String> destino) {
            this.destino = destino;
        }

        private void recibir(String parte) {
            recibido.append(parte);
            soltar(false);
        }

        private void terminar(String completo) {
            if (completo.length() > recibido.length()) recibido.append(completo.substring(recibido.length()));
            soltar(true);
        }

        private void soltar(boolean fin) {
            if (cerrado) return;
            int marca = recibido.indexOf(MARCA, enviado);
            int hasta = marca >= 0 ? marca : recibido.length() - (fin || recibido.length() == 0 || recibido.charAt(recibido.length() - 1) != '@' ? 0 : 1);
            if (hasta > enviado) {
                destino.accept(recibido.substring(enviado, hasta));
                enviado = hasta;
            }
            cerrado = marca >= 0;
        }
    }
}
