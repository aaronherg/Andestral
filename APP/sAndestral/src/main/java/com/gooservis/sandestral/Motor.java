package com.gooservis.sandestral;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class Motor {
    public record Proyecto(String id, String nombre) {
    }

    private final Configuracion configuracion;
    private final ClienteApi api;
    private final Ejecutor ejecutor;
    private final ExecutorService tareas = Executors.newCachedThreadPool(r -> {
        Thread hilo = new Thread(r, "sandestral-orden");
        hilo.setDaemon(true);
        return hilo;
    });
    private final LinkedBlockingQueue<Boolean> avisos = new LinkedBlockingQueue<>();
    private final HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private volatile WebSocket socket;
    private volatile String estado = "Sin vincular";
    private volatile List<Proyecto> proyectos = List.of();
    private volatile boolean pausado;
    private final AtomicInteger enCurso = new AtomicInteger();
    private final AtomicInteger respuestas = new AtomicInteger();
    private final AtomicInteger trabajos = new AtomicInteger();
    private final AtomicInteger entregas = new AtomicInteger();
    private volatile Map<String, Boolean> planes = Map.of();
    private volatile Consumer<String> bitacora = texto -> {
    };
    private volatile Runnable cambio = () -> {
    };

    public Motor(Configuracion configuracion, ClienteApi api) {
        this.configuracion = configuracion;
        this.api = api;
        this.ejecutor = new Ejecutor(configuracion);
    }

    public void escuchar(Consumer<String> nuevaBitacora, Runnable nuevoCambio) {
        bitacora = nuevaBitacora;
        cambio = nuevoCambio;
    }

    public String estado() {
        return estado;
    }

    public List<Proyecto> proyectos() {
        return proyectos;
    }

    public boolean pausado() {
        return pausado;
    }

    public void pausar(boolean valor) {
        pausado = valor;
        cambio.run();
        despertar();
    }

    public boolean ocupado() {
        return enCurso.get() > 0;
    }

    public int respuestas() {
        return respuestas.get();
    }

    public int trabajos() {
        return trabajos.get();
    }

    public int entregas() {
        return entregas.get();
    }

    public Map<String, Boolean> planes() {
        return planes;
    }

    public void revisarPlanes() {
        tareas.execute(() -> {
            Map<String, Boolean> nuevo = new LinkedHashMap<>();
            for (String motor : List.of("claude", "openai")) {
                try {
                    nuevo.put(motor, Boolean.TRUE.equals(new Planes().estado(motor).get("listo")));
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (Exception error) {
                    nuevo.put(motor, false);
                }
            }
            planes = nuevo;
            cambio.run();
        });
    }

    public void iniciar() {
        Thread hilo = new Thread(this::ciclo, "sandestral");
        hilo.setDaemon(true);
        hilo.start();
        revisarPlanes();
    }

    public void despertar() {
        avisos.offer(true);
    }

    private void ciclo() {
        long proximosProyectos = 0;
        long proximoSocket = 0;
        while (true) {
            try {
                if (!configuracion.vinculado()) {
                    cambiar("Sin vincular", List.of());
                    cerrarSocket();
                    avisos.poll(2, TimeUnit.SECONDS);
                    continue;
                }
                if (pausado) {
                    cambiar("En pausa", proyectos);
                    cerrarSocket();
                    avisos.poll(2, TimeUnit.SECONDS);
                    continue;
                }
                long ahora = System.currentTimeMillis();
                if (socket == null && ahora >= proximoSocket) {
                    proximoSocket = ahora + 30_000;
                    conectarSocket();
                }
                if (ahora >= proximosProyectos) {
                    proximosProyectos = ahora + 10_000;
                    List<Proyecto> lista = new ArrayList<>();
                    api.enviar("proyectos", Map.of()).forEach(p -> lista.add(new Proyecto(p.path("proyectoId").asText(), p.path("nombre").asText())));
                    cambiar("Conectado", lista);
                } else {
                    cambiar("Conectado", proyectos);
                }
                JsonNode ordenes = api.enviar("ordenes", Map.of());
                for (JsonNode orden : ordenes) {
                    tareas.execute(() -> {
                        enCurso.incrementAndGet();
                        cambio.run();
                        try {
                            atender(orden);
                        } catch (InterruptedException error) {
                            Thread.currentThread().interrupt();
                        } catch (Exception error) {
                            bitacora.accept("No se pudo responder al servidor: " + error.getMessage());
                        } finally {
                            enCurso.decrementAndGet();
                            cambio.run();
                        }
                    });
                }
            } catch (ClienteApi.NoVinculado error) {
                configuracion.datos().token = "";
                configuracion.guardar();
                bitacora.accept(error.getMessage());
            } catch (InterruptedException error) {
                return;
            } catch (Exception error) {
                cambiar("Sin conexión con el servidor", proyectos);
                cerrarSocket();
                try {
                    avisos.poll(5, TimeUnit.SECONDS);
                } catch (InterruptedException interrumpido) {
                    return;
                }
            }
        }
    }

    private void atender(JsonNode orden) throws IOException, InterruptedException {
        String id = orden.path("ordenId").asText();
        String tipo = orden.path("tipo").asText();
        JsonNode datos = orden.path("datos");
        String detalle = datos.path("ruta").asText(datos.path("comando").asText(datos.path("rama").asText()));
        if (!tipo.equals("planes")) bitacora.accept(tipo.replace('_', ' ') + " · " + detalle);
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("ordenId", id);
        try {
            respuesta.put("datos", ejecutor.ejecutar(tipo, datos, parte -> {
                try {
                    return api.enviar("parcial", Map.of("ordenId", id, "datos", Map.of("texto", parte))).path("vigente").asBoolean();
                } catch (IOException error) {
                    return false;
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }));
            respuesta.put("correcto", true);
            if (tipo.equals("pensar")) respuestas.incrementAndGet();
            if (tipo.equals("trabajar")) trabajos.incrementAndGet();
            if (tipo.equals("integrar")) entregas.incrementAndGet();
        } catch (IOException | RuntimeException error) {
            respuesta.put("datos", Map.of("error", String.valueOf(error.getMessage())));
            respuesta.put("correcto", false);
            bitacora.accept("No se pudo: " + error.getMessage());
        }
        api.enviar("resultado", respuesta);
    }

    private void cambiar(String nuevo, List<Proyecto> lista) {
        if (nuevo.equals(estado) && lista.equals(proyectos)) return;
        estado = nuevo;
        proyectos = lista;
        cambio.run();
    }

    private void cerrarSocket() {
        WebSocket actual = socket;
        socket = null;
        if (actual != null) actual.abort();
    }

    private void conectarSocket() {
        try {
            JsonNode credencial = api.enviar("credencial", Map.of());
            if (!credencial.path("disponible").asBoolean()) return;
            URI destino = URI.create(credencial.path("url").asText() + "?apikey=" + codificar(credencial.path("apikey").asText())
                    + "&usuario=" + codificar(credencial.path("usuario").asText()));
            socket = cliente.newWebSocketBuilder().buildAsync(destino, new WebSocket.Listener() {
                @Override
                public CompletionStage<?> onText(WebSocket origen, CharSequence datos, boolean ultimo) {
                    if (datos.toString().contains("\"message\"")) despertar();
                    origen.request(1);
                    return null;
                }

                @Override
                public CompletionStage<?> onClose(WebSocket origen, int codigo, String razon) {
                    socket = null;
                    return null;
                }

                @Override
                public void onError(WebSocket origen, Throwable error) {
                    socket = null;
                }
            }).get(8, TimeUnit.SECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        } catch (Exception error) {
            socket = null;
        }
    }

    private static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
