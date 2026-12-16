package com.gooservis.sandestral;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Arranque {
    private Arranque() {
    }

    private static String sistema() {
        return System.getProperty("os.name", "").toLowerCase();
    }

    private static Path archivo() {
        Path casa = Path.of(System.getProperty("user.home"));
        if (sistema().contains("win")) {
            String datos = System.getenv("APPDATA");
            Path base = datos == null ? casa.resolve("AppData").resolve("Roaming") : Path.of(datos);
            return base.resolve(Path.of("Microsoft", "Windows", "Start Menu", "Programs", "Startup", "sAndestral.vbs"));
        }
        if (sistema().contains("mac")) return casa.resolve(Path.of("Library", "LaunchAgents", "com.gooservis.sandestral.plist"));
        return casa.resolve(Path.of(".config", "autostart", "sandestral.desktop"));
    }

    public static boolean activo() {
        return Files.isRegularFile(archivo());
    }

    private static Path jar() {
        try {
            Path ruta = Path.of(Arranque.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return Files.isRegularFile(ruta) ? ruta.toAbsolutePath() : null;
        } catch (URISyntaxException | SecurityException error) {
            return null;
        }
    }

    public static void activar(boolean activar) throws IOException {
        Path destino = archivo();
        if (!activar) {
            Files.deleteIfExists(destino);
            return;
        }
        Path jar = jar();
        if (jar == null) throw new IOException("Ejecuta sAndestral desde sAndestral.jar para iniciarlo con el equipo.");
        String so = sistema();
        Path java = Path.of(System.getProperty("java.home"), "bin", so.contains("win") ? "javaw.exe" : "java");
        String contenido;
        if (so.contains("win")) {
            contenido = "CreateObject(\"WScript.Shell\").Run \"\"\"" + java + "\"\" -jar \"\"" + jar + "\"\" --oculto\", 0, False\r\n";
        } else if (so.contains("mac")) {
            contenido = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<plist version=\"1.0\"><dict><key>Label</key><string>com.gooservis.sandestral</string>"
                    + "<key>ProgramArguments</key><array><string>" + java + "</string><string>-jar</string><string>" + jar
                    + "</string><string>--oculto</string></array><key>RunAtLoad</key><true/></dict></plist>\n";
        } else {
            contenido = "[Desktop Entry]\nType=Application\nName=sAndestral\nExec=\"" + java + "\" -jar \"" + jar + "\" --oculto\n";
        }
        Files.createDirectories(destino.getParent());
        Files.writeString(destino, contenido, so.contains("win") ? StandardCharsets.UTF_16 : StandardCharsets.UTF_8);
    }
}
