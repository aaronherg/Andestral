package com.gooservis.andestral.Services.Luminis;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Service
public class LuminisClient {
    private static final Logger LOG = LoggerFactory.getLogger(LuminisClient.class);
    private final RestClient http;
    private final ObjectMapper json;
    private final boolean habilitado;
    private final String base;
    private final String clave;
    private final String claveDispositivos;

    public LuminisClient(ObjectMapper json,
                         @Value("${app.luminis.enabled}") boolean habilitado,
                         @Value("${app.luminis.base-url}") String base,
                         @Value("${app.luminis.api-key}") String clave,
                         @Value("${app.luminis.dispositivos-api-key}") String claveDispositivos,
                         @Value("${app.luminis.timeout-ms}") int espera) {
        this.json = json;
        this.habilitado = habilitado;
        this.base = base.strip().replaceAll("/+$", "");
        this.clave = clave.strip();
        this.claveDispositivos = claveDispositivos.strip();
        var fabrica = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofMillis(espera))
                .followRedirects(HttpClient.Redirect.NEVER).build());
        fabrica.setReadTimeout(Duration.ofMillis(espera));
        this.http = RestClient.builder().requestFactory(fabrica).build();
    }

    public boolean listo() {
        return habilitado && !clave.isEmpty() && !claveDispositivos.isEmpty();
    }

    public String socket() {
        return base.replaceFirst("^http", "ws") + "/socket";
    }

    public String claveDispositivos() {
        return claveDispositivos;
    }

    public void publicar(String origen, String destino, Object mensaje) {
        if (!listo()) return;
        try {
            http.post().uri(base + "/api/luminis/mensajes/add")
                    .header("X-Api-Key", clave)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(json.writeValueAsString(Map.of("origen", origen, "destino", destino, "mensaje", mensaje)))
                    .retrieve().toBodilessEntity();
        } catch (Exception error) {
            LOG.warn("Luminis no recibió el evento: {}", error.getClass().getSimpleName());
        }
    }
}
