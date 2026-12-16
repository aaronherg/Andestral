package com.gooservis.andestral.Services.IA;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class CerebroOpenAI implements Cerebro {
    private static final String BASE = "https://api.openai.com/v1";
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Encargo encargo;
    private final List<Map<String, Object>> entrada = new ArrayList<>();
    private String anterior;

    public CerebroOpenAI(Encargo encargo) {
        this.encargo = encargo;
        encargo.historial().forEach(t -> entrada.add(Map.of("role", t.delAgente() ? "assistant" : "user", "content", t.texto())));
    }

    @Override
    @SuppressWarnings("unchecked")
    public Respuesta responder(Consumer<String> fragmento) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("model", encargo.modelo());
        cuerpo.put("instructions", encargo.sistema());
        cuerpo.put("input", entrada);
        cuerpo.put("stream", true);
        if (anterior != null) cuerpo.put("previous_response_id", anterior);
        if (encargo.modelo().startsWith("gpt-5") || encargo.modelo().startsWith("gpt-6") || encargo.modelo().startsWith("o")) {
            cuerpo.put("reasoning", Map.of("effort", "xhigh".equals(encargo.esfuerzo()) || "max".equals(encargo.esfuerzo()) ? "high" : encargo.esfuerzo()));
        }
        if (!encargo.herramientas().isEmpty() || encargo.web()) {
            List<Object> herramientas = new ArrayList<>(encargo.herramientas().stream().map(h -> {
                Map<String, Object> campos = new LinkedHashMap<>();
                h.campos().forEach((nombre, detalle) -> campos.put(nombre, Map.of("type", "string", "description", detalle)));
                return Map.of("type", "function", "name", h.nombre(), "description", h.descripcion(),
                        "parameters", Map.of("type", "object", "properties", campos, "required", h.requeridos(), "additionalProperties", false),
                        "strict", true);
            }).toList());
            if (encargo.web()) herramientas.add(Map.of("type", "web_search"));
            cuerpo.put("tools", herramientas);
        }
        StringBuilder texto = new StringBuilder();
        List<Uso> usos = new ArrayList<>();
        try {
            HttpRequest solicitud = HttpRequest.newBuilder(URI.create(BASE + "/responses"))
                    .timeout(Duration.ofMinutes(10))
                    .header("Authorization", "Bearer " + encargo.clave())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(cuerpo)))
                    .build();
            HttpResponse<InputStream> respuesta = HTTP.send(solicitud, HttpResponse.BodyHandlers.ofInputStream());
            try (BufferedReader lector = new BufferedReader(new InputStreamReader(respuesta.body(), StandardCharsets.UTF_8))) {
                if (respuesta.statusCode() >= 300) throw fallo(respuesta.statusCode(), String.join("", lector.lines().toList()));
                String linea;
                while ((linea = lector.readLine()) != null) {
                    if (!linea.startsWith("data:")) continue;
                    String dato = linea.substring(5).trim();
                    if (dato.equals("[DONE]")) break;
                    JsonNode evento = JSON.readTree(dato);
                    String tipo = evento.path("type").asString("");
                    if (tipo.equals("response.output_text.delta")) {
                        String parte = evento.path("delta").asString("");
                        texto.append(parte);
                        fragmento.accept(parte);
                    } else if (tipo.equals("response.output_item.done") && evento.path("item").path("type").asString("").equals("function_call")) {
                        JsonNode item = evento.path("item");
                        usos.add(new Uso(item.path("call_id").asString(""), item.path("name").asString(""),
                                JSON.readValue(item.path("arguments").asString("{}"), Map.class)));
                    } else if (tipo.equals("response.completed")) {
                        anterior = evento.path("response").path("id").asString(null);
                    } else if (tipo.equals("response.failed") || tipo.equals("error")) {
                        throw new IllegalStateException("OpenAI no pudo completar la respuesta.");
                    }
                }
            }
        } catch (IOException error) {
            throw new IllegalStateException("No fue posible conectar con OpenAI.", error);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la consulta a OpenAI.", error);
        }
        entrada.clear();
        return new Respuesta(texto.toString(), usos, 0, false);
    }

    @Override
    public void resultados(List<Resultado> resultados) {
        resultados.forEach(r -> entrada.add(Map.of("type", "function_call_output", "call_id", r.id(), "output", r.contenido())));
    }

    private static IllegalStateException fallo(int estado, String cuerpo) {
        String detalle = "";
        try {
            detalle = JSON.readTree(cuerpo).path("error").path("message").asString("");
        } catch (Exception ignorado) {
            detalle = "";
        }
        return new IllegalStateException("OpenAI respondió " + estado + (detalle.isEmpty() ? "" : ": " + detalle));
    }

    public static List<String> modelos(String clave) {
        try {
            HttpRequest solicitud = HttpRequest.newBuilder(URI.create(BASE + "/models"))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + clave).GET().build();
            HttpResponse<String> respuesta = HTTP.send(solicitud, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() >= 300) throw fallo(respuesta.statusCode(), respuesta.body());
            List<String> modelos = new ArrayList<>();
            JSON.readTree(respuesta.body()).path("data").forEach(m -> modelos.add(m.path("id").asString("")));
            return modelos.stream()
                    .filter(m -> m.startsWith("gpt-") || m.startsWith("o") || m.contains("codex"))
                    .filter(m -> !m.matches(".*(audio|realtime|transcribe|tts|image|search|embedding|moderation|instruct).*"))
                    .filter(m -> !m.matches(".*\\d{4}-\\d{2}-\\d{2}$"))
                    .sorted().toList();
        } catch (IOException error) {
            throw new IllegalStateException("No fue posible conectar con OpenAI.", error);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la consulta a OpenAI.", error);
        }
    }
}
