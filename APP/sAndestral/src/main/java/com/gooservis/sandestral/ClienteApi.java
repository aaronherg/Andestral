package com.gooservis.sandestral;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

public class ClienteApi {
    public static class NoVinculado extends IOException {
        public NoVinculado(String mensaje) {
            super(mensaje);
        }
    }

    static final ObjectMapper JSON = new ObjectMapper();
    private final Configuracion configuracion;
    private final HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    public ClienteApi(Configuracion configuracion) {
        this.configuracion = configuracion;
    }

    public JsonNode enviar(String ruta, Map<String, ?> cuerpo) throws IOException, InterruptedException {
        String servidor = configuracion.datos().servidor.strip().replaceAll("/+$", "");
        URI destino;
        try {
            destino = URI.create(servidor + "/api/conector/" + ruta);
        } catch (IllegalArgumentException error) {
            throw new IOException("La dirección del servidor no es válida.");
        }
        HttpRequest.Builder peticion = HttpRequest.newBuilder(destino)
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(cuerpo), StandardCharsets.UTF_8));
        String token = configuracion.datos().token;
        if (!token.isBlank()) peticion.header("X-Estacion-Token", token);
        HttpResponse<String> respuesta = cliente.send(peticion.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        JsonNode raiz = JSON.readTree(respuesta.body());
        if (respuesta.statusCode() == 403) throw new NoVinculado(raiz.path("mensage").asText("Este equipo ya no está vinculado."));
        if (respuesta.statusCode() >= 300) throw new IOException(raiz.path("mensage").asText("El servidor respondió " + respuesta.statusCode()));
        return raiz.path("data");
    }

    public void vincular(String servidor, String codigo, String nombre) throws IOException, InterruptedException {
        configuracion.datos().servidor = servidor.strip();
        configuracion.datos().token = "";
        JsonNode datos = enviar("vincular", Map.of("codigo", codigo.strip(), "nombre", nombre.strip(),
                "sistema", System.getProperty("os.name"), "motores", java.util.List.of()));
        configuracion.datos().token = datos.path("token").asText();
        configuracion.datos().nombre = nombre.strip();
        configuracion.guardar();
    }
}
