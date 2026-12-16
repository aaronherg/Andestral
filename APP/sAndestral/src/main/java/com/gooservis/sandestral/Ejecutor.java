package com.gooservis.sandestral;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public class Ejecutor {
    private static final Set<String> IGNORADAS = Set.of(".git", "node_modules", "target", "build", ".gradle", ".idea", "dist", "out");
    private static final int MAXIMO = 60_000;

    private record Salida(int codigo, String texto) {
    }

    private final Configuracion configuracion;

    public Ejecutor(Configuracion configuracion) {
        this.configuracion = configuracion;
    }

    private final Planes planes = new Planes();

    public Map<String, Object> ejecutar(String tipo, JsonNode datos) throws IOException, InterruptedException {
        return ejecutar(tipo, datos, parte -> true);
    }

    public Map<String, Object> ejecutar(String tipo, JsonNode datos, Predicate<String> parcial) throws IOException, InterruptedException {
        if (tipo.equals("planes")) return planes.estado(datos.path("motor").asText());
        if (tipo.equals("pensar")) return texto(planes.pensar(datos, parcial));
        String proyectoId = datos.path("proyectoId").asText();
        String elegida = configuracion.datos().carpetas.get(proyectoId);
        if (elegida == null || !Files.isDirectory(Path.of(elegida))) {
            throw new IOException("Falta elegir en sAndestral la carpeta del proyecto " + datos.path("proyecto").asText() + ".");
        }
        Path repositorio = Path.of(elegida);
        if (tipo.startsWith("carpeta_")) return directo(tipo, repositorio, datos, parcial);
        Path trabajo = Configuracion.carpeta().resolve("trabajo").resolve(proyectoId).resolve("tarea-" + datos.path("tareaId").asText());
        String rama = datos.path("rama").asText();
        if (!rama.matches("andestral/tarea-\\d+")) throw new IOException("La rama pedida no es válida.");
        return switch (tipo) {
            case "preparar" -> preparar(repositorio, trabajo, rama);
            case "listar_archivos" -> texto(listar(trabajo, datos.path("ruta").asText(".")));
            case "buscar" -> texto(buscar(trabajo, datos.path("texto").asText()));
            case "leer_archivo" -> texto(leer(trabajo, datos.path("ruta").asText()));
            case "escribir_archivo" -> escribir(trabajo, datos.path("ruta").asText(), datos.path("contenido").asText());
            case "editar_archivo" -> editar(trabajo, datos.path("ruta").asText(), datos.path("buscar").asText(), datos.path("poner").asText());
            case "ejecutar" -> correr(trabajo, datos.path("comando").asText());
            case "trabajar" -> texto(planes.trabajar(datos, resolver(trabajo, "."), datos.path("comandos").asBoolean() && configuracion.datos().comandos, parcial));
            case "entregar" -> entregar(repositorio, trabajo, rama, datos.path("mensaje").asText("Cambios"));
            case "integrar" -> integrar(repositorio, trabajo, rama);
            default -> throw new IOException("Orden desconocida: " + tipo);
        };
    }

    private Map<String, Object> directo(String tipo, Path proyecto, JsonNode datos, Predicate<String> parcial) throws IOException, InterruptedException {
        String ruta = datos.path("ruta").asText(".");
        return switch (tipo) {
            case "carpeta_listar_archivos" -> texto(listarTodo(proyecto, ruta));
            case "carpeta_leer_archivo" -> texto(leer(proyecto, ruta));
            case "carpeta_crear_carpeta" -> {
                Files.createDirectories(resolver(proyecto, ruta));
                yield texto("Carpeta creada: " + ruta);
            }
            case "carpeta_crear_archivo" -> {
                if (Files.exists(resolver(proyecto, ruta))) throw new IOException("Ese archivo ya existe. Para cambiarlo usa una tarea.");
                escribir(proyecto, ruta, datos.path("contenido").asText());
                yield texto("Archivo creado: " + ruta);
            }
            case "carpeta_buscar" -> texto(buscar(proyecto, datos.path("texto").asText()));
            case "carpeta_escribir_archivo" -> escribir(proyecto, ruta, datos.path("contenido").asText());
            case "carpeta_editar_archivo" -> editar(proyecto, ruta, datos.path("buscar").asText(), datos.path("poner").asText());
            case "carpeta_ejecutar" -> correr(proyecto, datos.path("comando").asText());
            case "carpeta_hacer" -> texto(planes.trabajar(datos, proyecto.toRealPath(), datos.path("comandos").asBoolean() && configuracion.datos().comandos, parcial));
            default -> throw new IOException("Orden desconocida: " + tipo);
        };
    }

    private String listarTodo(Path proyecto, String ruta) throws IOException {
        Path base = resolver(proyecto, ".");
        try (var hijos = Files.list(resolver(proyecto, ruta))) {
            String lista = hijos.filter(p -> !IGNORADAS.contains(p.getFileName().toString()))
                    .map(p -> base.relativize(p).toString().replace('\\', '/') + (Files.isDirectory(p) ? "/" : ""))
                    .sorted().limit(500).collect(java.util.stream.Collectors.joining("\n"));
            return lista.isEmpty() ? "La carpeta está vacía." : lista;
        }
    }

    private void iniciarSiEstaVacia(Path repositorio) throws IOException, InterruptedException {
        if (git(repositorio, "rev-parse", "--verify", "HEAD").codigo() == 0) return;
        boolean propio = Files.isDirectory(repositorio.resolve(".git"));
        try (var hijos = Files.list(repositorio)) {
            if (hijos.anyMatch(p -> !p.getFileName().toString().equals(".git") && !Files.isDirectory(p))) return;
        }
        if (!propio) exigir(repositorio, "init", "-q");
        confirmar(repositorio, "commit", "--allow-empty", "-q", "-m", "Inicio del proyecto");
    }

    private Map<String, Object> preparar(Path repositorio, Path trabajo, String rama) throws IOException, InterruptedException {
        iniciarSiEstaVacia(repositorio);
        if (git(repositorio, "rev-parse", "--verify", "HEAD").codigo() != 0) {
            throw new IOException("La carpeta del proyecto necesita ser un repositorio Git con al menos un commit.");
        }
        if (!Files.isDirectory(trabajo)) {
            Files.createDirectories(trabajo.getParent());
            exigir(repositorio, "worktree", "prune");
            boolean existe = git(repositorio, "rev-parse", "--verify", "refs/heads/" + rama).codigo() == 0;
            if (existe) exigir(repositorio, "worktree", "add", trabajo.toString(), rama);
            else exigir(repositorio, "worktree", "add", "-b", rama, trabajo.toString(), "HEAD");
        }
        return texto("Listo.");
    }

    private Map<String, Object> entregar(Path repositorio, Path trabajo, String rama, String mensaje) throws IOException, InterruptedException {
        exigir(trabajo, "add", "-A");
        if (git(trabajo, "diff", "--cached", "--quiet").codigo() != 0) confirmar(trabajo, "commit", "-m", mensaje);
        String numeros = exigir(repositorio, "diff", "--numstat", "HEAD..." + rama);
        List<String> archivos = new ArrayList<>();
        int agregadas = 0;
        int quitadas = 0;
        for (String linea : numeros.lines().filter(l -> !l.isBlank()).toList()) {
            String[] partes = linea.split("\t", 3);
            if (partes.length < 3) continue;
            agregadas += partes[0].matches("\\d+") ? Integer.parseInt(partes[0]) : 0;
            quitadas += partes[1].matches("\\d+") ? Integer.parseInt(partes[1]) : 0;
            archivos.add(partes[2]);
        }
        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("archivos", String.join("\n", archivos));
        resultado.put("agregadas", agregadas);
        resultado.put("quitadas", quitadas);
        resultado.put("diferencias", recortar(exigir(repositorio, "diff", "HEAD..." + rama)));
        return resultado;
    }

    private Map<String, Object> integrar(Path repositorio, Path trabajo, String rama) throws IOException, InterruptedException {
        if (!exigir(repositorio, "status", "--porcelain", "--untracked-files=no").isBlank()) {
            throw new IOException("Guarda con commit tus cambios en la carpeta del proyecto antes de integrar.");
        }
        Salida union = gitConIdentidad(repositorio, "merge", "--no-ff", "--no-edit", rama);
        if (union.codigo() != 0) {
            git(repositorio, "merge", "--abort");
            throw new IOException("La rama " + rama + " choca con tus cambios y no se integró.");
        }
        if (Files.isDirectory(trabajo)) git(repositorio, "worktree", "remove", "--force", trabajo.toString());
        git(repositorio, "branch", "-d", rama);
        return texto("Integrada.");
    }

    private void confirmar(Path carpeta, String... argumentos) throws IOException, InterruptedException {
        Salida salida = gitConIdentidad(carpeta, argumentos);
        if (salida.codigo() != 0) throw new IOException("Git no pudo guardar los cambios: " + salida.texto());
    }

    private Salida gitConIdentidad(Path carpeta, String... argumentos) throws IOException, InterruptedException {
        if (!git(carpeta, "config", "user.email").texto().isBlank()) return git(carpeta, argumentos);
        List<String> todo = new ArrayList<>(List.of("-c", "user.name=Andestral", "-c", "user.email=agentes@andestral.local"));
        todo.addAll(Arrays.asList(argumentos));
        return git(carpeta, todo.toArray(String[]::new));
    }

    private String exigir(Path carpeta, String... argumentos) throws IOException, InterruptedException {
        Salida salida = git(carpeta, argumentos);
        if (salida.codigo() != 0) throw new IOException("Git falló: " + salida.texto().strip());
        return salida.texto();
    }

    private Salida git(Path carpeta, String... argumentos) throws IOException, InterruptedException {
        List<String> comando = new ArrayList<>(List.of("git", "-c", "core.quotepath=false"));
        comando.addAll(Arrays.asList(argumentos));
        return proceso(carpeta, comando, 90);
    }

    private Salida proceso(Path carpeta, List<String> comando, int segundos) throws IOException, InterruptedException {
        File registro = File.createTempFile("sandestral", ".log");
        try {
            Process proceso = new ProcessBuilder(comando).directory(carpeta.toFile()).redirectErrorStream(true).redirectOutput(registro).start();
            proceso.getOutputStream().close();
            if (!proceso.waitFor(segundos, TimeUnit.SECONDS)) {
                proceso.descendants().forEach(ProcessHandle::destroyForcibly);
                proceso.destroyForcibly();
                throw new IOException("El comando tardó demasiado y se detuvo.");
            }
            return new Salida(proceso.exitValue(), new String(Files.readAllBytes(registro.toPath()), StandardCharsets.UTF_8));
        } finally {
            Files.deleteIfExists(registro.toPath());
        }
    }

    private Map<String, Object> correr(Path trabajo, String orden) throws IOException, InterruptedException {
        if (!configuracion.datos().comandos) throw new IOException("En este equipo los comandos están apagados. Actívalos en sAndestral.");
        if (orden.isBlank()) throw new IOException("Falta el comando.");
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        Salida salida = proceso(trabajo, windows ? List.of("cmd", "/c", orden) : List.of("sh", "-c", orden), 300);
        String texto = salida.texto().length() > 8000 ? salida.texto().substring(salida.texto().length() - 8000) : salida.texto();
        return texto("Código de salida " + salida.codigo() + "\n" + texto);
    }

    private Path resolver(Path trabajo, String relativa) throws IOException {
        if (!Files.isDirectory(trabajo)) throw new IOException("La copia de trabajo no está preparada.");
        Path base = trabajo.toRealPath();
        Path destino = base.resolve(relativa.isBlank() ? "." : relativa).normalize();
        Path existente = destino;
        while (existente != null && !Files.exists(existente)) existente = existente.getParent();
        if (existente == null || !destino.startsWith(base) || !existente.toRealPath().startsWith(base)) {
            throw new IOException("Esa ruta está fuera del proyecto.");
        }
        for (Path parte : base.relativize(destino)) {
            if (parte.toString().equalsIgnoreCase(".git")) throw new IOException("No se puede tocar la carpeta de Git.");
        }
        return destino;
    }

    private List<Path> archivos(Path desde) throws IOException {
        List<Path> lista = new ArrayList<>();
        Files.walkFileTree(desde, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path carpeta, BasicFileAttributes atributos) {
                boolean saltar = !carpeta.equals(desde) && IGNORADAS.contains(carpeta.getFileName().toString());
                return saltar ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path archivo, BasicFileAttributes atributos) {
                if (atributos.isRegularFile()) lista.add(archivo);
                return lista.size() >= 3000 ? FileVisitResult.TERMINATE : FileVisitResult.CONTINUE;
            }
        });
        return lista;
    }

    private String listar(Path trabajo, String ruta) throws IOException {
        Path carpeta = resolver(trabajo, ruta);
        Path base = trabajo.toRealPath();
        return recortar(String.join("\n", archivos(carpeta).stream().map(a -> base.relativize(a).toString().replace('\\', '/')).sorted().toList()));
    }

    private String buscar(Path trabajo, String texto) throws IOException {
        if (texto.isBlank()) throw new IOException("Falta el texto a buscar.");
        Path base = resolver(trabajo, ".");
        StringBuilder hallazgos = new StringBuilder();
        for (Path archivo : archivos(base)) {
            if (Files.size(archivo) > 400_000) continue;
            String[] lineas = new String(Files.readAllBytes(archivo), StandardCharsets.UTF_8).split("\n");
            for (int i = 0; i < lineas.length && hallazgos.length() < 20_000; i++) {
                if (!lineas[i].contains(texto)) continue;
                String linea = lineas[i].strip();
                hallazgos.append(base.relativize(archivo).toString().replace('\\', '/')).append(':').append(i + 1).append(": ")
                        .append(linea.length() > 200 ? linea.substring(0, 200) : linea).append('\n');
            }
        }
        return hallazgos.length() == 0 ? "Sin coincidencias." : hallazgos.toString();
    }

    private String leer(Path trabajo, String ruta) throws IOException {
        Path archivo = resolver(trabajo, ruta);
        if (!Files.isRegularFile(archivo)) throw new IOException("Ese archivo no existe.");
        if (Files.size(archivo) > 400_000) throw new IOException("El archivo es demasiado grande para leerlo completo.");
        return Files.readString(archivo, StandardCharsets.UTF_8);
    }

    private Map<String, Object> escribir(Path trabajo, String ruta, String contenido) throws IOException {
        Path archivo = resolver(trabajo, ruta);
        Files.createDirectories(archivo.getParent());
        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
        return texto("Archivo guardado.");
    }

    private Map<String, Object> editar(Path trabajo, String ruta, String buscar, String poner) throws IOException {
        String contenido = leer(trabajo, ruta);
        String fragmento = contenido.contains("\r\n") ? buscar.replace("\r\n", "\n").replace("\n", "\r\n") : buscar;
        String nuevo = contenido.contains("\r\n") ? poner.replace("\r\n", "\n").replace("\n", "\r\n") : poner;
        int primera = fragmento.isEmpty() ? -1 : contenido.indexOf(fragmento);
        if (primera < 0 || contenido.indexOf(fragmento, primera + 1) >= 0) throw new IOException("El fragmento debe aparecer exactamente una vez.");
        return escribir(trabajo, ruta, contenido.substring(0, primera) + nuevo + contenido.substring(primera + fragmento.length()));
    }

    private static String recortar(String valor) {
        return valor.length() > MAXIMO ? valor.substring(0, MAXIMO) + "\n… recortado" : valor;
    }

    private static Map<String, Object> texto(String valor) {
        return Map.of("texto", valor);
    }
}
