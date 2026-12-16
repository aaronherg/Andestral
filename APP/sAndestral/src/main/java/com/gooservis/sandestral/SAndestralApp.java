package com.gooservis.sandestral;

import java.awt.AWTException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileLock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public final class SAndestralApp {
    private static FileLock candado;

    private final Configuracion configuracion = new Configuracion();
    private final ClienteApi api = new ClienteApi(configuracion);
    private final Motor motor = new Motor(configuracion, api);
    private final JFrame ventana = new JFrame("sAndestral");
    private final JPanel contenido = columna();
    private final JTextArea actividad = new JTextArea(8, 40);
    private Image icono;
    private boolean bandeja;

    public static void main(String[] argumentos) throws IOException {
        RandomAccessFile archivo = new RandomAccessFile(Configuracion.carpeta().resolve("sandestral.lock").toFile(), "rw");
        candado = archivo.getChannel().tryLock();
        if (candado == null) {
            if (!GraphicsEnvironment.isHeadless()) JOptionPane.showMessageDialog(null, "sAndestral ya está abierto en este equipo.");
            return;
        }
        boolean oculto = Arrays.asList(argumentos).contains("--oculto");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        SwingUtilities.invokeLater(() -> new SAndestralApp().mostrar(oculto));
    }

    private static JPanel columna() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Tema.PAPEL);
        return panel;
    }

    private static JPanel fila(Component... partes) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component parte : partes) panel.add(parte);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }

    private void mostrar(boolean oculto) {
        try {
            icono = ImageIO.read(SAndestralApp.class.getResource("/sandestral/logotipo_clean.png"));
            ventana.setIconImage(icono);
        } catch (IOException error) {
            icono = null;
        }
        bandeja = instalarBandeja();
        contenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        actividad.setEditable(false);
        actividad.setFont(Tema.CHICA);
        actividad.setForeground(Tema.SUAVE);
        actividad.setBackground(Tema.HOJA);
        ventana.setContentPane(new JPanel(new BorderLayout()));
        ventana.getContentPane().add(new JScrollPane(contenido), BorderLayout.CENTER);
        ventana.setSize(700, 640);
        ventana.setLocationRelativeTo(null);
        ventana.setDefaultCloseOperation(bandeja ? JFrame.HIDE_ON_CLOSE : JFrame.EXIT_ON_CLOSE);
        motor.escuchar(texto -> SwingUtilities.invokeLater(() -> actividad.insert(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + "  " + texto + "\n", 0)),
                () -> SwingUtilities.invokeLater(this::pintar));
        pintar();
        motor.iniciar();
        ventana.setVisible(!oculto || !bandeja || !configuracion.vinculado());
    }

    private boolean instalarBandeja() {
        if (!SystemTray.isSupported() || icono == null) return false;
        PopupMenu menu = new PopupMenu();
        MenuItem abrir = new MenuItem("Abrir sAndestral");
        abrir.addActionListener(e -> ventana.setVisible(true));
        MenuItem salir = new MenuItem("Salir");
        salir.addActionListener(e -> System.exit(0));
        menu.add(abrir);
        menu.add(salir);
        TrayIcon elemento = new TrayIcon(icono, "sAndestral", menu);
        elemento.setImageAutoSize(true);
        elemento.addActionListener(e -> ventana.setVisible(true));
        try {
            SystemTray.getSystemTray().add(elemento);
            return true;
        } catch (AWTException error) {
            return false;
        }
    }

    private void pintar() {
        contenido.removeAll();
        boolean vinculado = configuracion.vinculado();
        contenido.add(fila(Tema.etiqueta("sAndestral", Tema.TITULO, Tema.TINTA),
                Tema.etiqueta(motor.estado(), Tema.TEXTO, "Conectado".equals(motor.estado()) ? Tema.VERDE : Tema.ROJO)));
        if (!vinculado) pintarVinculo();
        else pintarTrabajo();
        contenido.add(Box.createVerticalGlue());
        contenido.revalidate();
        contenido.repaint();
    }

    private void pintarVinculo() {
        JTextField servidor = Tema.campo(configuracion.datos().servidor);
        JTextField codigo = Tema.campo("");
        JTextField nombre = Tema.campo(configuracion.datos().nombre.isBlank() ? System.getenv().getOrDefault("COMPUTERNAME", "Mi equipo") : configuracion.datos().nombre);
        contenido.add(fila(Tema.etiqueta("En la app: Estaciones → Agregar equipo. Escribe aquí el código.", Tema.TEXTO, Tema.SUAVE)));
        contenido.add(fila(Tema.etiqueta("Servidor", Tema.TEXTO, Tema.TINTA), servidor));
        contenido.add(fila(Tema.etiqueta("Código", Tema.TEXTO, Tema.TINTA), codigo));
        contenido.add(fila(Tema.etiqueta("Nombre", Tema.TEXTO, Tema.TINTA), nombre));
        contenido.add(fila(Tema.boton("Vincular este equipo", () -> {
            String direccion = servidor.getText();
            String valor = codigo.getText();
            String equipo = nombre.getText();
            new Thread(() -> {
                try {
                    api.vincular(direccion, valor, equipo);
                    motor.despertar();
                    SwingUtilities.invokeLater(this::pintar);
                } catch (Exception error) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(ventana, error.getMessage(), "No se pudo vincular", JOptionPane.ERROR_MESSAGE));
                }
            }).start();
        })));
    }

    private void pintarTrabajo() {
        contenido.add(fila(Tema.etiqueta("Proyectos de este equipo", Tema.TEXTO, Tema.TINTA)));
        if (motor.proyectos().isEmpty()) {
            contenido.add(fila(Tema.etiqueta("Asigna un proyecto a este equipo desde la app (Estaciones).", Tema.CHICA, Tema.SUAVE)));
        }
        for (Motor.Proyecto proyecto : motor.proyectos()) {
            String carpeta = configuracion.datos().carpetas.get(proyecto.id());
            JPanel tarjeta = columna();
            tarjeta.setBackground(Tema.HOJA);
            tarjeta.setBorder(Tema.lapiz(8));
            tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);
            tarjeta.add(fila(Tema.etiqueta(proyecto.nombre(), Tema.TEXTO, Tema.TINTA), Tema.boton(carpeta == null ? "Elegir carpeta" : "Cambiar carpeta", () -> elegir(proyecto.id()))));
            tarjeta.add(fila(Tema.etiqueta(carpeta == null ? "Sin carpeta: los agentes no pueden trabajar aquí." : carpeta, Tema.CHICA, carpeta == null ? Tema.ROJO : Tema.SUAVE)));
            tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, tarjeta.getPreferredSize().height));
            contenido.add(tarjeta);
            contenido.add(Box.createVerticalStrut(8));
        }
        contenido.add(fila(casilla("Permitir que los agentes ejecuten comandos (compilar y probar)", configuracion.datos().comandos, activo -> {
            configuracion.datos().comandos = activo;
            configuracion.guardar();
        })));
        contenido.add(fila(Tema.etiqueta("Los comandos corren con tu usuario de este equipo, sin caja de arena.", Tema.CHICA, Tema.SUAVE)));
        contenido.add(fila(casilla("Iniciar con el equipo", Arranque.activo(), activo -> {
            try {
                Arranque.activar(activo);
            } catch (IOException error) {
                JOptionPane.showMessageDialog(ventana, error.getMessage());
                pintar();
            }
        })));
        contenido.add(fila(Tema.boton("Desvincular", () -> {
            configuracion.datos().token = "";
            configuracion.guardar();
            motor.despertar();
            pintar();
        })));
        contenido.add(fila(Tema.etiqueta("Actividad", Tema.TEXTO, Tema.TINTA)));
        JScrollPane registro = new JScrollPane(actividad);
        registro.setBorder(Tema.lapiz(4));
        registro.setAlignmentX(Component.LEFT_ALIGNMENT);
        registro.setPreferredSize(new Dimension(600, 180));
        contenido.add(registro);
    }

    private JCheckBox casilla(String texto, boolean valor, java.util.function.Consumer<Boolean> accion) {
        JCheckBox casilla = new JCheckBox(texto, valor);
        casilla.setFont(Tema.TEXTO);
        casilla.setForeground(Tema.TINTA);
        casilla.setOpaque(false);
        casilla.addActionListener(e -> accion.accept(casilla.isSelected()));
        return casilla;
    }

    private void elegir(String proyectoId) {
        JFileChooser selector = new JFileChooser();
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        String actual = configuracion.datos().carpetas.get(proyectoId);
        if (actual != null) selector.setCurrentDirectory(new File(actual));
        if (selector.showOpenDialog(ventana) == JFileChooser.APPROVE_OPTION) {
            configuracion.datos().carpetas.put(proyectoId, selector.getSelectedFile().getAbsolutePath());
            configuracion.guardar();
            pintar();
        }
    }
}
