package com.gooservis.sandestral;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class Planes {
    private static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase().contains("win");

    private record Salida(int codigo, String texto) {
    }

    public Map<String, Object> estado(String motor) throws IOException, InterruptedException {
        boolean codex = "openai".equals(motor);
        List<String> programa = codex ? codex() : claude();
        String nombre = codex ? "Codex" : "Claude Code";
        if (programa == null) return Map.of("listo", false, "detalle", nombre + " no está instalado en ese equipo.");
        List<String> comando = new ArrayList<>(programa);
        comando.addAll(codex ? List.of("login", "status") : List.of("auth", "status"));
        Salida salida = correr(comando, carpetaCharla(), "", 30, linea -> true);
        boolean listo = codex ? salida.codigo() == 0 : salida.texto().replace(" ", "").contains("\"loggedIn\":true");
        if (!listo) return Map.of("listo", false, "detalle", "Abre " + nombre + " en ese equipo e inicia sesión con tu plan.");
        return Map.of("listo", true, "modelos", codex ? modelosCodex() : List.of());
    }

    public String pensar(JsonNode datos, Predicate<String> parcial) throws IOException, InterruptedException {
        Path carpeta = carpetaCharla();
        boolean web = datos.path("web").asBoolean();
        if ("openai".equals(datos.path("motor").asText())) {
            return codexEjecutar(datos, carpeta, datos.path("sistema").asText() + "\n\nConversación:\n" + datos.path("conversacion").asText(), "read-only", false, web, parcial, 280);
        }
        return claudeEjecutar(datos, carpeta, datos.path("conversacion").asText(), web ? "WebSearch" : "", "default", parcial, 280);
    }

    public String trabajar(JsonNode datos, Path trabajo, boolean comandos, Predicate<String> parcial) throws IOException, InterruptedException {
        boolean escribir = datos.path("escribir").asBoolean();
        String pedido = datos.path("pedido").asText() + (comandos ? "" : "\nNo ejecutes comandos en este equipo.");
        if ("openai".equals(datos.path("motor").asText())) {
            return codexEjecutar(datos, trabajo, datos.path("sistema").asText() + "\n\n" + pedido, escribir ? "workspace-write" : "read-only", comandos, false, parcial, 1750);
        }
        String herramientas = "Read,Glob,Grep" + (escribir ? ",Edit,Write" : "") + (comandos ? ",Bash" : "");
        return claudeEjecutar(datos, trabajo, pedido, herramientas, escribir ? "acceptEdits" : "default", parcial, 1750);
    }

    private String claudeEjecutar(JsonNode datos, Path carpeta, String entrada, String herramientas, String permisos,
                                  Predicate<String> parcial, int segundos) throws IOException, InterruptedException {
        List<String> programa = claude();
        if (programa == null) throw new IOException("Claude Code no está instalado en este equipo.");
        Path sistema = Files.createTempFile("andestral", ".txt");
        try {
            Files.writeString(sistema, datos.path("sistema").asText(), StandardCharsets.UTF_8);
            List<String> comando = new ArrayList<>(programa);
            comando.addAll(List.of("-p", "--model", modelo(datos), "--effort", datos.path("esfuerzo").asText("medium"),
                    "--setting-sources=", "--strict-mcp-config", "--no-session-persistence", "--system-prompt-file", sistema.toString(),
                    "--permission-mode", permisos, "--output-format", "stream-json", "--include-partial-messages", "--verbose"));
            if (herramientas.isEmpty()) comando.add("--tools=");
            else comando.addAll(List.of("--tools", herramientas, "--allowedTools", herramientas));
            StringBuilder texto = new StringBuilder();
            String[] fin = new String[2];
            Salida salida = correr(comando, carpeta, entrada, segundos, linea -> {
                JsonNode evento = leer(linea);
                if (evento == null) return true;
                String tipo = evento.path("type").asText();
                if (tipo.equals("result")) {
                    fin[evento.path("is_error").asBoolean() ? 1 : 0] = evento.path("result").asText();
                } else if (tipo.equals("stream_event")) {
                    JsonNode delta = evento.path("event").path("delta");
                    if (delta.path("type").asText().equals("text_delta")) {
                        texto.append(delta.path("text").asText());
                        return parcial.test(delta.path("text").asText());
                    }
                }
                return true;
            });
            if (fin[1] != null) throw new IOException("Claude Code: " + fin[1]);
            if (fin[0] != null) return fin[0];
            if (salida.codigo() != 0 && texto.length() == 0) throw new IOException("Claude Code no pudo responder: " + cola(salida.texto()));
            return texto.toString();
        } finally {
            Files.deleteIfExists(sistema);
        }
    }

    private String codexEjecutar(JsonNode datos, Path carpeta, String entrada, String caja, boolean comandos, boolean web,
                                 Predicate<String> parcial, int segundos) throws IOException, InterruptedException {
        List<String> programa = codex();
        if (programa == null) throw new IOException("Codex no está instalado en este equipo.");
        List<String> comando = new ArrayList<>(programa);
        String esfuerzo = datos.path("esfuerzo").asText("medium");
        comando.addAll(List.of("exec", "--json", "--skip-git-repo-check", "--ephemeral", "--ignore-user-config", "-s", caja,
                "-c", "approval_policy=never", "-c", "model_reasoning_effort=" + (esfuerzo.equals("max") ? "xhigh" : esfuerzo), "-m", modelo(datos)));
        if (WINDOWS) comando.addAll(List.of("-c", "windows.sandbox=unelevated"));
        if (!comandos && caja.equals("read-only") && carpeta.equals(carpetaCharla())) comando.addAll(List.of("--disable", "shell_tool"));
        if (web) comando.addAll(List.of("-c", "web_search=live"));
        comando.add("-");
        StringBuilder texto = new StringBuilder();
        String[] fallo = new String[1];
        Salida salida = correr(comando, carpeta, entrada, segundos, linea -> {
            JsonNode evento = leer(linea);
            if (evento == null) return true;
            if (evento.path("type").asText().equals("turn.failed")) fallo[0] = evento.path("error").path("message").asText();
            JsonNode item = evento.path("item");
            if (evento.path("type").asText().equals("item.completed") && item.path("type").asText().equals("agent_message")) {
                String parte = (texto.length() == 0 ? "" : "\n") + item.path("text").asText();
                texto.append(parte);
                return parcial.test(parte);
            }
            return true;
        });
        if (fallo[0] != null) throw new IOException("Codex: " + cola(fallo[0]));
        if (texto.length() == 0) throw new IOException("Codex no pudo responder: " + cola(salida.texto()));
        return texto.toString();
    }

    private static String modelo(JsonNode datos) throws IOException {
        String modelo = datos.path("modelo").asText();
        if (!modelo.matches("[A-Za-z0-9._-]+")) throw new IOException("El modelo pedido no es válido.");
        return modelo;
    }

    private static JsonNode leer(String linea) {
        if (!linea.startsWith("{")) return null;
        try {
            return ClienteApi.JSON.readTree(linea);
        } catch (IOException error) {
            return null;
        }
    }

    private static String cola(String texto) {
        String limpio = texto.strip();
        return limpio.length() > 300 ? limpio.substring(limpio.length() - 300) : limpio;
    }

    private Salida correr(List<String> comando, Path carpeta, String entrada, int segundos, Predicate<String> linea) throws IOException, InterruptedException {
        ProcessBuilder constructor = new ProcessBuilder(comando).directory(carpeta.toFile()).redirectErrorStream(true);
        constructor.environment().keySet().removeIf(k -> k.equalsIgnoreCase("ANTHROPIC_API_KEY") || k.equalsIgnoreCase("ANTHROPIC_AUTH_TOKEN")
                || k.equalsIgnoreCase("OPENAI_API_KEY") || k.startsWith("CLAUDECODE") || k.startsWith("CLAUDE_CODE"));
        Process proceso = constructor.start();
        Thread vigia = new Thread(() -> {
            try {
                if (!proceso.waitFor(segundos, TimeUnit.SECONDS)) terminar(proceso);
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        });
        vigia.setDaemon(true);
        vigia.start();
        try (OutputStream salida = proceso.getOutputStream()) {
            salida.write(entrada.getBytes(StandardCharsets.UTF_8));
        }
        StringBuilder todo = new StringBuilder();
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(proceso.getInputStream(), StandardCharsets.UTF_8))) {
            String actual;
            while ((actual = lector.readLine()) != null) {
                if (todo.length() < 20_000) todo.append(actual).append('\n');
                if (!linea.test(actual)) {
                    terminar(proceso);
                    throw new IOException("Se interrumpió la respuesta.");
                }
            }
        }
        proceso.waitFor(10, TimeUnit.SECONDS);
        vigia.interrupt();
        return new Salida(proceso.isAlive() ? -1 : proceso.exitValue(), todo.toString());
    }

    private static void terminar(Process proceso) {
        proceso.descendants().forEach(ProcessHandle::destroyForcibly);
        proceso.destroyForcibly();
    }

    private static Path carpetaCharla() throws IOException {
        return Files.createDirectories(Configuracion.carpeta().resolve("charla"));
    }

    private static List<String> modelosCodex() {
        Path cache = Path.of(System.getProperty("user.home"), ".codex", "models_cache.json");
        List<String> modelos = new ArrayList<>();
        try {
            if (Files.isRegularFile(cache)) {
                ClienteApi.JSON.readTree(cache.toFile()).path("models").forEach(m -> {
                    String nombre = m.path("slug").asText();
                    if (!nombre.isEmpty() && !nombre.contains("review") && !nombre.contains("reserve")) modelos.add(nombre);
                });
            }
        } catch (IOException error) {
            modelos.clear();
        }
        return modelos;
    }

    private static Path enRuta(String... nombres) {
        String ruta = System.getenv("PATH");
        if (ruta == null) return null;
        for (String carpeta : ruta.split(File.pathSeparator)) {
            for (String nombre : nombres) {
                try {
                    Path posible = Path.of(carpeta, nombre);
                    if (Files.isRegularFile(posible)) return posible;
                } catch (RuntimeException error) {
                    break;
                }
            }
        }
        return null;
    }

    private static List<String> claude() throws IOException {
        Path casa = Path.of(System.getProperty("user.home"));
        Path directo = enRuta(WINDOWS ? new String[]{"claude.exe"} : new String[]{"claude"});
        if (directo == null) {
            Path local = casa.resolve(".local").resolve("bin").resolve(WINDOWS ? "claude.exe" : "claude");
            if (Files.isRegularFile(local)) directo = local;
        }
        Path extensiones = casa.resolve(".vscode").resolve("extensions");
        if (directo == null && Files.isDirectory(extensiones)) {
            try (Stream<Path> lista = Files.list(extensiones)) {
                directo = lista.filter(p -> p.getFileName().toString().startsWith("anthropic.claude-code-"))
                        .map(p -> p.resolve("resources").resolve("native-binary").resolve(WINDOWS ? "claude.exe" : "claude"))
                        .filter(Files::isRegularFile)
                        .max(Comparator.comparingLong(p -> p.toFile().lastModified())).orElse(null);
            }
        }
        return directo == null ? null : List.of(directo.toString());
    }

    private static List<String> codex() {
        if (!WINDOWS) {
            Path directo = enRuta("codex");
            return directo == null ? null : List.of(directo.toString());
        }
        String datos = System.getenv("APPDATA");
        Path guion = datos == null ? null : Path.of(datos, "npm", "node_modules", "@openai", "codex", "bin", "codex.js");
        Path node = enRuta("node.exe");
        if (guion != null && node != null && Files.isRegularFile(guion)) return List.of(node.toString(), guion.toString());
        Path directo = enRuta("codex.exe");
        return directo == null ? null : List.of(directo.toString());
    }
}
