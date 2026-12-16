package com.gooservis.andestral.Services.Voz;

import jakarta.annotation.PreDestroy;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class VozServiceImpl implements VozService {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private final HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private final Map<String, CompletableFuture<byte[]>> pendientes = new ConcurrentHashMap<>();
    private final String voz;
    private final String python;
    private final String librerias;
    private final String azureClave;
    private final String azureRegion;
    private final String velocidad;
    private Process proceso;
    private OutputStream entrada;

    public VozServiceImpl(@Value("${app.voz.nombre}") String voz,
                          @Value("${app.voz.python}") String python,
                          @Value("${app.voz.librerias}") String librerias,
                          @Value("${app.voz.azure-key}") String azureClave,
                          @Value("${app.voz.azure-region}") String azureRegion,
                          @Value("${app.voz.velocidad}") String velocidad) {
        this.velocidad = velocidad.strip().matches("[+-]\\d{1,2}%") ? velocidad.strip() : "+0%";
        this.voz = voz;
        this.python = python;
        this.librerias = librerias;
        this.azureClave = azureClave.strip();
        this.azureRegion = azureRegion.strip();
    }

    @Override
    public byte[] sintetizar(String texto, String pedida) {
        String elegida = pedida == null || pedida.isBlank() ? voz : pedida;
        String limpio = texto.replaceAll("[*_`#>|]", " ").strip();
        if (limpio.isEmpty()) return new byte[0];
        try {
            return azureClave.isEmpty() ? local(limpio, elegida) : azure(limpio, elegida);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la voz.", error);
        } catch (Exception error) {
            throw new IllegalStateException("No fue posible generar la voz.", error);
        }
    }

    private byte[] azure(String texto, String voz) throws IOException, InterruptedException {
        String ssml = "<speak version='1.0' xml:lang='en-US'><voice name='" + voz + "'><prosody rate='" + velocidad + "'>" + escapar(texto) + "</prosody></voice></speak>";
        HttpRequest solicitud = HttpRequest.newBuilder(URI.create("https://" + azureRegion + ".tts.speech.microsoft.com/cognitiveservices/v1"))
                .timeout(Duration.ofSeconds(20))
                .header("Ocp-Apim-Subscription-Key", azureClave)
                .header("Content-Type", "application/ssml+xml")
                .header("X-Microsoft-OutputFormat", "audio-24khz-48kbitrate-mono-mp3")
                .header("User-Agent", "Andestral")
                .POST(HttpRequest.BodyPublishers.ofString(ssml, StandardCharsets.UTF_8))
                .build();
        HttpResponse<byte[]> respuesta = cliente.send(solicitud, HttpResponse.BodyHandlers.ofByteArray());
        if (respuesta.statusCode() != 200) throw new IOException("Azure Speech respondió " + respuesta.statusCode());
        return respuesta.body();
    }

    private byte[] local(String texto, String voz) throws Exception {
        String id = UUID.randomUUID().toString();
        CompletableFuture<byte[]> futuro = new CompletableFuture<>();
        pendientes.put(id, futuro);
        try {
            synchronized (this) {
                asegurar();
                entrada.write((JSON.writeValueAsString(Map.of("id", id, "texto", texto, "voz", voz, "velocidad", velocidad)) + "\n").getBytes(StandardCharsets.UTF_8));
                entrada.flush();
            }
            return futuro.get(20, TimeUnit.SECONDS);
        } finally {
            pendientes.remove(id);
        }
    }

    private void asegurar() throws IOException {
        if (proceso != null && proceso.isAlive()) return;
        Path guion = Files.createTempFile("andestral-voz", ".py");
        guion.toFile().deleteOnExit();
        try (InputStream origen = new ClassPathResource("voz/voz.py").getInputStream()) {
            Files.copy(origen, guion, StandardCopyOption.REPLACE_EXISTING);
        }
        ProcessBuilder constructor = new ProcessBuilder(python, "-u", guion.toString()).redirectError(ProcessBuilder.Redirect.DISCARD);
        if (!librerias.isBlank()) constructor.environment().put("PYTHONPATH", new File(librerias).getAbsolutePath());
        proceso = constructor.start();
        entrada = proceso.getOutputStream();
        Process actual = proceso;
        Thread lector = new Thread(() -> leer(actual), "andestral-voz");
        lector.setDaemon(true);
        lector.start();
    }

    private void leer(Process actual) {
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(actual.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                JsonNode respuesta = JSON.readTree(linea);
                CompletableFuture<byte[]> futuro = pendientes.get(respuesta.path("id").asString(""));
                if (futuro == null) continue;
                if (respuesta.has("audio")) futuro.complete(Base64.getDecoder().decode(respuesta.path("audio").asString("")));
                else futuro.completeExceptionally(new IOException(respuesta.path("error").asString("")));
            }
        } catch (IOException ignorado) {
            actual.destroy();
        }
        pendientes.values().forEach(f -> f.completeExceptionally(new IOException("El proceso de voz terminó.")));
    }

    @PreDestroy
    public void detener() {
        if (proceso != null) proceso.destroy();
    }

    private static String escapar(String valor) {
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&apos;").replace("\"", "&quot;");
    }
}
