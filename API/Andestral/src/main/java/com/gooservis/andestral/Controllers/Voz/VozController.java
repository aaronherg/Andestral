package com.gooservis.andestral.Controllers.Voz;

import com.gooservis.andestral.Componentes.Respuestas;
import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.Componentes.Voces;
import com.gooservis.andestral.Models.Equipo.Miembro;
import com.gooservis.andestral.Services.Equipo.MiembroService;
import com.gooservis.andestral.Parameters.Voz.VozParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.Agentes.AgenteService;
import com.gooservis.andestral.Services.IA.Cerebro;
import com.gooservis.andestral.Services.Seguridad.ContextoAutenticacionService;
import com.gooservis.andestral.Services.Voz.VozService;
import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/api/voz")
public class VozController {
    private static final JsonMapper JSON = JsonMapper.builder().build();

    private record Frase(String texto, byte[] audio) {
    }

    private final VozService voz;
    private final AgenteService agentes;
    private final MiembroService miembros;
    private final Voces voces;
    private final ContextoAutenticacionService contextoService;
    private final ExecutorService hilos = Executors.newCachedThreadPool();

    public VozController(VozService voz, AgenteService agentes, ContextoAutenticacionService contextoService, MiembroService miembros, Voces voces) {
        this.miembros = miembros;
        this.voces = voces;
        this.voz = voz;
        this.agentes = agentes;
        this.contextoService = contextoService;
    }

    @PreDestroy
    public void detener() {
        hilos.shutdownNow();
    }

    @PostMapping("/hablar")
    public ResponseEntity<?> hablar(@RequestBody(required = false) VozParameters parametro, HttpServletRequest request) {
        try {
            contextoService.resolver(request);
            String texto = parametro == null ? "" : Texto.limpio(parametro.getTexto());
            if (texto.isEmpty() || texto.length() > 2000) throw new IllegalArgumentException("Escribe un texto para leer.");
            String elegida = voces.existe(parametro.getVoz()) ? parametro.getVoz() : null;
            return Respuestas.ok(Base64.getEncoder().encodeToString(voz.sintetizar(texto, elegida)), "Voz generada");
        } catch (Exception error) {
            return Respuestas.error(error);
        }
    }

    @PostMapping("/conversar")
    public ResponseEntity<StreamingResponseBody> conversar(@RequestBody(required = false) VozParameters parametro, HttpServletRequest request) {
        try {
            ContextoAutenticacion contexto = contextoService.resolver(request);
            if (parametro == null || parametro.getMiembroId() == null || Texto.limpio(parametro.getTexto()).isEmpty()) {
                throw new IllegalArgumentException("Falta el agente o lo que se dijo.");
            }
            List<Cerebro.Turno> historial = new ArrayList<>();
            if (parametro.getHistorial() != null) {
                parametro.getHistorial().stream().skip(Math.max(0, parametro.getHistorial().size() - 20))
                        .filter(t -> !Texto.limpio(t.getTexto()).isEmpty())
                        .forEach(t -> historial.add(new Cerebro.Turno(Boolean.TRUE.equals(t.getDelAgente()), t.getTexto())));
            }
            historial.add(new Cerebro.Turno(false, parametro.getTexto().trim()));
            Miembro miembro = miembros.obtener(contexto, parametro.getMiembroId());
            String suya = miembro.getVoz();
            StreamingResponseBody cuerpo = salida -> transmitir(salida, contexto, parametro.getMiembroId(), historial, suya);
            return ResponseEntity.ok().header("Content-Type", "application/x-ndjson; charset=utf-8").body(cuerpo);
        } catch (Exception error) {
            String mensaje = error.getMessage() == null ? "Solicitud no válida" : error.getMessage();
            StreamingResponseBody cuerpo = salida -> escribir(salida, Map.of("error", mensaje));
            return ResponseEntity.status(error instanceof SecurityException ? 403 : 400)
                    .header("Content-Type", "application/x-ndjson; charset=utf-8").body(cuerpo);
        }
    }

    private void transmitir(OutputStream salida, ContextoAutenticacion contexto, Long miembroId, List<Cerebro.Turno> historial, String suya) throws IOException {
        LinkedBlockingQueue<CompletableFuture<Frase>> cola = new LinkedBlockingQueue<>();
        CompletableFuture<Frase> fin = CompletableFuture.completedFuture(null);
        String[] fallo = new String[1];
        var pensamiento = hilos.submit(() -> {
            StringBuilder pendiente = new StringBuilder();
            boolean[] primera = {true};
            try {
                agentes.conversar(contexto, miembroId, historial, parte -> {
                    if (Thread.currentThread().isInterrupted()) throw new IllegalStateException("Interrumpido");
                    pendiente.append(parte);
                    int corte;
                    while ((corte = corte(pendiente, primera[0])) > 0) {
                        primera[0] = false;
                        encolar(cola, pendiente.substring(0, corte), suya);
                        pendiente.delete(0, corte);
                    }
                });
                encolar(cola, pendiente.toString(), suya);
            } catch (Exception error) {
                fallo[0] = error.getMessage();
            } finally {
                cola.add(fin);
            }
        });
        try {
            while (true) {
                CompletableFuture<Frase> siguiente = cola.poll(10, TimeUnit.SECONDS);
                if (siguiente == null) {
                    escribir(salida, Map.of("texto", ""));
                    continue;
                }
                if (siguiente == fin) break;
                Frase frase = siguiente.join();
                escribir(salida, Map.of("texto", frase.texto(), "audio", Base64.getEncoder().encodeToString(frase.audio())));
            }
            if (fallo[0] != null) escribir(salida, Map.of("error", fallo[0]));
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        } catch (IOException | UncheckedIOException error) {
            pensamiento.cancel(true);
            throw error;
        }
    }

    private void encolar(LinkedBlockingQueue<CompletableFuture<Frase>> cola, String texto, String suya) {
        String frase = texto.strip();
        if (frase.isEmpty()) return;
        cola.add(CompletableFuture.supplyAsync(() -> {
            try {
                return new Frase(frase, voz.sintetizar(frase, suya));
            } catch (Exception error) {
                return new Frase(frase, new byte[0]);
            }
        }, hilos));
    }

    private static int corte(StringBuilder texto, boolean primera) {
        for (int i = 0; i < texto.length() - 1; i++) {
            char c = texto.charAt(i);
            boolean fin = (c == '.' || c == '!' || c == '?' || c == ':' || c == '\n') && Character.isWhitespace(texto.charAt(i + 1)) && i >= (primera ? 1 : 11);
            boolean pausa = c == ',' && i >= (primera ? 8 : 60) && Character.isWhitespace(texto.charAt(i + 1));
            if (fin || pausa) return i + 1;
        }
        return 0;
    }

    private static void escribir(OutputStream salida, Map<String, Object> linea) throws IOException {
        salida.write((JSON.writeValueAsString(linea) + "\n").getBytes(StandardCharsets.UTF_8));
        salida.flush();
    }
}
