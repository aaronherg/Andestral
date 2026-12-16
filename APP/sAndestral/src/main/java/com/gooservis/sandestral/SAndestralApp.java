package com.gooservis.sandestral;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileLock;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class SAndestralApp {
    private static FileLock candado;

    private SAndestralApp() {
    }

    public static void main(String[] argumentos) throws IOException {
        RandomAccessFile archivo = new RandomAccessFile(Configuracion.carpeta().resolve("sandestral.lock").toFile(), "rw");
        candado = archivo.getChannel().tryLock();
        if (candado == null) {
            if (!GraphicsEnvironment.isHeadless()) JOptionPane.showMessageDialog(null, "sAndestral ya está abierto en este equipo.");
            return;
        }
        boolean oculto = Arrays.asList(argumentos).contains("--oculto");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        Configuracion configuracion = new Configuracion();
        ClienteApi api = new ClienteApi(configuracion);
        Motor motor = new Motor(configuracion, api);
        SwingUtilities.invokeLater(() -> new Ventana(configuracion, api, motor).mostrar(oculto));
    }
}
