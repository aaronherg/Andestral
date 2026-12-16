package com.gooservis.andestral.Services.IA;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.JsonValue;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.helpers.MessageAccumulator;
import com.anthropic.models.messages.ContentBlockParam;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.RawMessageStreamEvent;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.Tool;
import com.anthropic.models.messages.ToolResultBlockParam;
import com.anthropic.models.messages.WebSearchTool20260318;
import com.anthropic.models.models.ModelInfo;
import com.anthropic.models.models.ModelListParams;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class CerebroClaude implements Cerebro {
    private final String modelo;
    private final AnthropicClient cliente;
    private final MessageCreateParams.Builder peticion;

    public CerebroClaude(Encargo encargo) {
        modelo = encargo.modelo();
        cliente = AnthropicOkHttpClient.builder().apiKey(encargo.clave()).build();
        peticion = MessageCreateParams.builder()
                .model(encargo.modelo())
                .maxTokens(16000L)
                .system(encargo.sistema())
                .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.of(encargo.esfuerzo())).build());
        if (encargo.modelo().startsWith("claude-opus-5") || encargo.modelo().startsWith("claude-fable-5-") || encargo.modelo().equals("claude-sonnet-5-5")) {
            peticion.putAdditionalHeader("anthropic-beta", "server-side-fallback-2026-07-01");
            peticion.putAdditionalBodyProperty("fallbacks", JsonValue.from("default"));
        }
        for (Turno turno : encargo.historial()) {
            if (turno.delAgente()) peticion.addAssistantMessage(turno.texto());
            else peticion.addUserMessage(turno.texto());
        }
        if (encargo.web()) peticion.addTool(WebSearchTool20260318.builder().maxUses(5L).build());
        for (Herramienta herramienta : encargo.herramientas()) {
            Map<String, Object> campos = new LinkedHashMap<>();
            herramienta.campos().forEach((nombre, detalle) -> campos.put(nombre, Map.of("type", "string", "description", detalle)));
            Tool.InputSchema.Properties.Builder propiedades = Tool.InputSchema.Properties.builder();
            campos.forEach((nombre, valor) -> propiedades.putAdditionalProperty(nombre, JsonValue.from(valor)));
            peticion.addTool(Tool.builder()
                    .name(herramienta.nombre())
                    .description(herramienta.descripcion())
                    .inputSchema(Tool.InputSchema.builder().properties(propiedades.build()).required(herramienta.requeridos()).build())
                    .build());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Respuesta responder(Consumer<String> fragmento) {
        MessageAccumulator acumulado = MessageAccumulator.create();
        try (StreamResponse<RawMessageStreamEvent> flujo = cliente.messages().createStreaming(peticion.build())) {
            flujo.stream()
                    .peek(acumulado::accumulate)
                    .flatMap(evento -> evento.contentBlockDelta().stream())
                    .flatMap(delta -> delta.delta().text().stream())
                    .forEach(texto -> fragmento.accept(texto.text()));
        }
        Message mensaje = acumulado.message();
        if (mensaje.stopReason().map(StopReason.REFUSAL::equals).orElse(false)) {
            throw new IllegalStateException("El modelo declinó responder a este pedido.");
        }
        peticion.addMessage(mensaje);
        StringBuilder texto = new StringBuilder();
        List<Uso> usos = new ArrayList<>();
        mensaje.content().forEach(bloque -> {
            bloque.text().ifPresent(t -> texto.append(t.text()));
            bloque.toolUse().ifPresent(u -> usos.add(new Uso(u.id(), u.name(), (Map<String, Object>) u._input().convert(Map.class))));
        });
        if (!usos.isEmpty() && mensaje.stopReason().map(StopReason.MAX_TOKENS::equals).orElse(false)) {
            throw new IllegalStateException("La respuesta del modelo quedó incompleta.");
        }
        boolean pausa = mensaje.stopReason().map(StopReason.PAUSE_TURN::equals).orElse(false);
        return new Respuesta(texto.toString(), usos, costo(mensaje), pausa);
    }

    private double costo(Message mensaje) {
        double entrada = modelo.contains("haiku") ? 0.10 : modelo.contains("sonnet") ? 2 : modelo.contains("fable") ? 8 : 4;
        double salida = modelo.contains("haiku") ? 0.50 : modelo.contains("sonnet") ? 10 : modelo.contains("fable") ? 40 : 20;
        var uso = mensaje.usage();
        long leidos = uso.inputTokens() + uso.cacheCreationInputTokens().orElse(0L) + uso.cacheReadInputTokens().orElse(0L);
        return (leidos * entrada + uso.outputTokens() * salida) / 1_000_000d;
    }

    @Override
    public void resultados(List<Resultado> resultados) {
        peticion.addMessage(MessageParam.ofUserOfContentBlockParams(resultados.stream()
                .map(r -> ContentBlockParam.ofToolResult(ToolResultBlockParam.builder().toolUseId(r.id()).content(r.contenido()).isError(r.error()).build()))
                .toList()));
    }

    public static List<String> modelos(String clave) {
        AnthropicClient cliente = AnthropicOkHttpClient.builder().apiKey(clave).build();
        return cliente.models().list(ModelListParams.builder().limit(100L).build()).data().stream().map(ModelInfo::id).toList();
    }
}
