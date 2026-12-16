package com.gooservis.sandestral;

import java.awt.AWTException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.MenuItem;
import java.awt.Point;
import java.awt.PopupMenu;
import java.awt.Rectangle;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public final class Ventana {
    private static final int ANCHO = 420;
    private static final int ALTO = 800;
    private static final String VERSION = "1.0.1";

    private final Configuracion configuracion;
    private final ClienteApi api;
    private final Motor motor;
    private final Deque<String> actividad = new ArrayDeque<>();
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new JPanel(cartas);
    private final JPanel vincular = Componentes.columna();
    private final JPanel estado = Componentes.columna();
    private JScrollPane desplazamiento;
    private JFrame marco;
    private TrayIcon icono;
    private boolean actividadAbierta = true;
    private boolean confirmando;

    public Ventana(Configuracion configuracion, ClienteApi api, Motor motor) {
        this.configuracion = configuracion;
        this.api = api;
        this.motor = motor;
    }

    public void mostrar(boolean oculto) {
        marco = new JFrame("sAndestral");
        marco.setUndecorated(true);
        marco.setBackground(new Color(0, 0, 0, 0));
        marco.setIconImages(List.of(Tema.isotipo(16), Tema.isotipo(32), Tema.isotipo(64), Tema.isotipo(128)));
        marco.setContentPane(lienzo());
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int alto = Math.min(ALTO, pantalla.height - 30);
        marco.setSize(ANCHO, alto);
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        marco.setLocation(area.x + area.width - ANCHO - 20, area.y + area.height - alto - 15);
        boolean bandeja = instalarBandeja();
        marco.setDefaultCloseOperation(bandeja ? JFrame.DO_NOTHING_ON_CLOSE : JFrame.EXIT_ON_CLOSE);
        motor.escuchar(this::anotar, () -> SwingUtilities.invokeLater(this::pintar));
        motor.iniciar();
        marco.setVisible(!oculto || !bandeja || !configuracion.vinculado());
    }

    JPanel lienzo() {
        JPanel raiz = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D d = Tema.suave(g);
                var forma = Tema.boceto(4, 4, getWidth() - 9, getHeight() - 9, 26, 99);
                d.setColor(Tema.PAPEL);
                d.fill(forma);
                Tema.grano(d, forma, getWidth(), getHeight());
                Tema.contorno(d, 4, 4, getWidth() - 9, getHeight() - 9, 26, Tema.TINTA, 2.2f, 99);
                d.dispose();
            }
        };
        raiz.setOpaque(false);
        raiz.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 8));
        raiz.add(barra(), BorderLayout.NORTH);
        contenido.setOpaque(false);
        vincular.setBorder(BorderFactory.createEmptyBorder(4, 22, 10, 22));
        estado.setBorder(BorderFactory.createEmptyBorder(4, 14, 8, 14));
        desplazamiento = new JScrollPane(estado, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER) {
        };
        desplazamiento.setOpaque(false);
        desplazamiento.getViewport().setOpaque(false);
        desplazamiento.setBorder(null);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(18);
        desplazamiento.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        contenido.add(vincular, "vincular");
        contenido.add(desplazamiento, "estado");
        raiz.add(contenido, BorderLayout.CENTER);
        construirVinculo();
        pintar();
        return raiz;
    }

    private JComponent barra() {
        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createEmptyBorder(6, 16, 4, 10));
        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        marca.setOpaque(false);
        marca.add(new JLabel(new javax.swing.ImageIcon(Tema.isotipo(28))));
        marca.add(Componentes.etiqueta("sAndestral", Tema.titulo(19f), Tema.TINTA));
        marca.add(Componentes.etiqueta("v" + VERSION, Tema.texto(13f), Tema.APAGADO));
        barra.add(marca, BorderLayout.WEST);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 2));
        botones.setOpaque(false);
        botones.add(botonBarra(Trazos.Tipo.MINIMIZAR, "Ocultar", () -> {
            if (icono != null) marco.setVisible(false);
            else marco.setState(JFrame.ICONIFIED);
        }));
        botones.add(botonBarra(Trazos.Tipo.CERRAR, "Cerrar", () -> {
            if (icono != null) marco.setVisible(false);
            else System.exit(0);
        }));
        barra.add(botones, BorderLayout.EAST);
        MouseAdapter arrastre = new MouseAdapter() {
            private Point inicio;

            @Override
            public void mousePressed(MouseEvent e) {
                inicio = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (inicio == null || marco == null) return;
                Point p = e.getLocationOnScreen();
                marco.setLocation(p.x - inicio.x - 8, p.y - inicio.y - 8);
            }
        };
        barra.addMouseListener(arrastre);
        barra.addMouseMotionListener(arrastre);
        return barra;
    }

    private JComponent botonBarra(Trazos.Tipo tipo, String ayuda, Runnable accion) {
        JLabel boton = new JLabel(new Trazos(tipo, 18, Tema.TINTA), SwingConstants.CENTER);
        boton.setPreferredSize(new Dimension(30, 28));
        boton.setToolTipText(ayuda);
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                accion.run();
            }
        });
        return boton;
    }

    private JComponent centrado(JComponent componente) {
        JPanel caja = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        caja.setOpaque(false);
        caja.add(componente);
        return Componentes.ajustar(caja);
    }

    private void construirVinculo() {
        vincular.removeAll();
        Componentes.Campo servidor = new Componentes.Campo(configuracion.datos().servidor);
        Componentes.Campo codigo = new Componentes.Campo("");
        codigo.setFont(Tema.titulo(24f));
        codigo.setHorizontalAlignment(SwingConstants.CENTER);
        Componentes.Campo nombre = new Componentes.Campo(configuracion.datos().nombre.isBlank()
                ? System.getenv().getOrDefault("COMPUTERNAME", "Mi equipo") : configuracion.datos().nombre);
        JLabel aviso = Componentes.etiqueta(" ", Tema.texto(15f), Tema.ROJO);
        vincular.add(centrado(new JLabel(new javax.swing.ImageIcon(Tema.isotipo(92)))));
        vincular.add(centrado(Componentes.etiqueta("Vincula este equipo", Tema.titulo(24f), Tema.TINTA)));
        vincular.add(centrado(Componentes.etiqueta("Aquí trabajarán tus agentes de Andestral.", Tema.texto(16f), Tema.SUAVE)));
        vincular.add(Componentes.aire(12));
        for (Object[] campo : new Object[][]{{"Servidor de Andestral", servidor}, {"Código del equipo", codigo}, {"Nombre del equipo", nombre}}) {
            vincular.add(Componentes.ajustar(Componentes.etiqueta((String) campo[0], Tema.titulo(13.5f), Tema.SUAVE)));
            vincular.add(Componentes.ajustar((JComponent) campo[1]));
            vincular.add(Componentes.aire(8));
        }
        vincular.add(centrado(aviso));
        Componentes.Boton boton = new Componentes.Boton("Vincular equipo", true, Trazos.Tipo.ENLACE, () -> {
            String direccion = servidor.getText();
            String valor = codigo.getText();
            String equipo = nombre.getText();
            aviso.setForeground(Tema.SUAVE);
            aviso.setText("Vinculando…");
            new Thread(() -> {
                try {
                    api.vincular(direccion, valor, equipo);
                    motor.despertar();
                    SwingUtilities.invokeLater(() -> {
                        aviso.setText(" ");
                        codigo.setText("");
                        pintar();
                    });
                } catch (Exception error) {
                    SwingUtilities.invokeLater(() -> {
                        aviso.setForeground(Tema.ROJO);
                        aviso.setText(error.getMessage() == null ? "No se pudo vincular." : error.getMessage());
                    });
                }
            }).start();
        });
        codigo.addActionListener(e -> boton.doClick());
        vincular.add(Componentes.ajustar(boton));
        vincular.add(javax.swing.Box.createVerticalGlue());
        vincular.add(centrado(Componentes.etiqueta("El código sale en la app: Estaciones, Agregar equipo", Tema.texto(14f), Tema.APAGADO)));
    }

    private void pintar() {
        if (!configuracion.vinculado()) {
            cartas.show(contenido, "vincular");
            return;
        }
        cartas.show(contenido, "estado");
        int posicion = desplazamiento.getVerticalScrollBar().getValue();
        estado.removeAll();
        String actual = motor.estado();
        Color color = "Conectado".equals(actual) ? Tema.VERDE : motor.pausado() ? Tema.NARANJA : Tema.ROJO;

        Componentes.Tarjeta cabecera = new Componentes.Tarjeta(new BorderLayout(12, 0), 5, 12, 14);
        Componentes.Anillo anillo = new Componentes.Anillo();
        anillo.estado(color, motor.ocupado());
        cabecera.add(anillo, BorderLayout.WEST);
        JPanel textos = Componentes.columna();
        textos.add(Componentes.etiqueta(configuracion.datos().nombre.isBlank() ? "Mi equipo" : configuracion.datos().nombre, Tema.titulo(19f), Tema.TINTA));
        textos.add(Componentes.etiqueta(motor.ocupado() && "Conectado".equals(actual) ? "Trabajando…" : actual, Tema.titulo(13.5f), color));
        textos.add(Componentes.etiqueta(configuracion.datos().servidor, Tema.texto(13.5f), Tema.APAGADO));
        cabecera.add(textos, BorderLayout.CENTER);
        estado.add(Componentes.ajustar(cabecera));
        estado.add(Componentes.aire(8));

        seccion("Proyectos de este equipo");
        Componentes.Tarjeta proyectos = new Componentes.Tarjeta(new BorderLayout(), 12, 6, 8);
        JPanel filas = Componentes.columna();
        if (motor.proyectos().isEmpty()) {
            filas.add(Componentes.fila(Trazos.Tipo.CARPETA, Tema.APAGADO, "Sin proyectos todavía", "Asígnalos desde la app, en Estaciones.", null, null));
        }
        boolean primero = true;
        for (Motor.Proyecto proyecto : motor.proyectos()) {
            if (!primero) filas.add(Componentes.separador());
            primero = false;
            String carpeta = configuracion.datos().carpetas.get(proyecto.id());
            String detalle = carpeta == null ? "Toca para elegir la carpeta"
                    : Componentes.recortar(estado.getFontMetrics(Tema.texto(14.5f)), carpeta, 270);
            filas.add(Componentes.fila(Trazos.Tipo.CARPETA, carpeta == null ? Tema.ROJO : Tema.VERDE, proyecto.nombre(), detalle,
                    new JLabel(new Trazos(carpeta == null ? Trazos.Tipo.MAS : Trazos.Tipo.CHECK, 18, carpeta == null ? Tema.ROJO : Tema.VERDE)),
                    () -> elegir(proyecto.id())));
        }
        proyectos.add(filas);
        estado.add(Componentes.ajustar(proyectos));
        estado.add(Componentes.aire(8));

        seccion("Tus planes en este equipo");
        Componentes.Tarjeta planes = new Componentes.Tarjeta(new BorderLayout(), 23, 6, 8);
        JPanel motores = Componentes.columna();
        motores.add(plan("claude", "Claude Code"));
        motores.add(Componentes.separador());
        motores.add(plan("openai", "Codex"));
        planes.add(motores);
        estado.add(Componentes.ajustar(planes));
        estado.add(Componentes.aire(8));

        Componentes.Tarjeta numeros = new Componentes.Tarjeta(new GridLayout(1, 3), 31, 9, 6);
        numeros.add(Componentes.dato(String.valueOf(motor.respuestas()), "Respuestas"));
        numeros.add(Componentes.dato(String.valueOf(motor.trabajos()), "Tareas"));
        numeros.add(Componentes.dato(String.valueOf(motor.entregas()), "Integradas"));
        estado.add(Componentes.ajustar(numeros));
        estado.add(Componentes.aire(8));

        Componentes.Tarjeta ajustes = new Componentes.Tarjeta(new BorderLayout(), 47, 6, 8);
        JPanel opciones = Componentes.columna();
        opciones.add(Componentes.fila(Trazos.Tipo.TERMINAL, Tema.TINTA, "Ejecutar comandos", "Compilar y probar con tu usuario",
                new Componentes.Interruptor(configuracion.datos().comandos, activo -> {
                    configuracion.datos().comandos = activo;
                    configuracion.guardar();
                }), null));
        opciones.add(Componentes.separador());
        opciones.add(Componentes.fila(Trazos.Tipo.ENCENDER, Tema.TINTA, "Iniciar con el equipo", "Arranca solo y queda oculto",
                new Componentes.Interruptor(Arranque.activo(), activo -> {
                    try {
                        Arranque.activar(activo);
                    } catch (Exception error) {
                        anotar(error.getMessage());
                        SwingUtilities.invokeLater(this::pintar);
                    }
                }), null));
        ajustes.add(opciones);
        estado.add(Componentes.ajustar(ajustes));
        estado.add(Componentes.aire(6));

        JPanel cabeza = Componentes.fila(Trazos.Tipo.CHEVRON, Tema.APAGADO, "Actividad",
                actividad.isEmpty() ? "Nada todavía" : Componentes.recortar(estado.getFontMetrics(Tema.texto(14.5f)), actividad.peekFirst(), 300), null, () -> {
                    actividadAbierta = !actividadAbierta;
                    pintar();
                });
        estado.add(cabeza);
        if (actividadAbierta && !actividad.isEmpty()) {
            Componentes.Tarjeta lista = new Componentes.Tarjeta(new BorderLayout(), 53, 8, 12);
            JPanel lineas = Componentes.columna();
            actividad.stream().limit(6).forEach(linea -> lineas.add(Componentes.etiqueta(
                    Componentes.recortar(estado.getFontMetrics(Tema.texto(14f)), linea, 340), Tema.texto(14f), Tema.SUAVE)));
            lista.add(lineas);
            estado.add(Componentes.ajustar(lista));
        }
        estado.add(Componentes.aire(8));

        JPanel abajo = new JPanel(new GridLayout(1, 2, 8, 0));
        abajo.setOpaque(false);
        abajo.add(new Componentes.Boton(motor.pausado() ? "Reanudar" : "Pausar", motor.pausado(),
                motor.pausado() ? Trazos.Tipo.SEGUIR : Trazos.Tipo.PAUSA, () -> motor.pausar(!motor.pausado())));
        abajo.add(new Componentes.Boton(confirmando ? "Toca otra vez" : "Desvincular", false, Trazos.Tipo.SALIR, this::desvincular));
        estado.add(Componentes.ajustar(abajo));
        estado.revalidate();
        estado.repaint();
        SwingUtilities.invokeLater(() -> desplazamiento.getVerticalScrollBar().setValue(posicion));
    }

    private void seccion(String texto) {
        JLabel etiqueta = Componentes.etiqueta(texto, Tema.titulo(13f), Tema.APAGADO);
        etiqueta.setBorder(BorderFactory.createEmptyBorder(0, 8, 2, 0));
        estado.add(Componentes.ajustar(etiqueta));
    }

    private JPanel plan(String codigo, String nombre) {
        Boolean listo = motor.planes().get(codigo);
        String detalle = listo == null ? "Comprobando…" : listo ? "Con tu sesión iniciada" : "Sin instalar o sin sesión";
        Color color = listo == null ? Tema.APAGADO : listo ? Tema.VERDE : Tema.NARANJA;
        return Componentes.fila(Trazos.Tipo.CHISPA, color, nombre, detalle,
                new JLabel(new Trazos(Boolean.TRUE.equals(listo) ? Trazos.Tipo.CHECK : Trazos.Tipo.MAS, 18, color)), motor::revisarPlanes);
    }

    private void desvincular() {
        if (!confirmando) {
            confirmando = true;
            pintar();
            javax.swing.Timer espera = new javax.swing.Timer(3500, e -> {
                confirmando = false;
                pintar();
            });
            espera.setRepeats(false);
            espera.start();
            return;
        }
        confirmando = false;
        configuracion.datos().token = "";
        configuracion.guardar();
        motor.despertar();
        pintar();
    }

    private void elegir(String proyectoId) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Carpeta del proyecto (repositorio Git)");
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        String actual = configuracion.datos().carpetas.get(proyectoId);
        if (actual != null) selector.setCurrentDirectory(new File(actual));
        if (selector.showOpenDialog(marco) == JFileChooser.APPROVE_OPTION) {
            configuracion.datos().carpetas.put(proyectoId, selector.getSelectedFile().getAbsolutePath());
            configuracion.guardar();
            pintar();
        }
    }

    private void anotar(String texto) {
        SwingUtilities.invokeLater(() -> {
            actividad.addFirst(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + "  " + texto);
            while (actividad.size() > 30) actividad.removeLast();
            if (icono != null && !marco.isVisible() && texto.startsWith("trabajar")) {
                icono.displayMessage("sAndestral", "Un agente está trabajando en tu equipo.", TrayIcon.MessageType.NONE);
            }
            pintar();
        });
    }

    private boolean instalarBandeja() {
        if (!SystemTray.isSupported()) return false;
        PopupMenu menu = new PopupMenu();
        MenuItem abrir = new MenuItem("Abrir sAndestral");
        abrir.addActionListener(e -> marco.setVisible(true));
        MenuItem salir = new MenuItem("Salir");
        salir.addActionListener(e -> System.exit(0));
        menu.add(abrir);
        menu.add(salir);
        TrayIcon elemento = new TrayIcon(Tema.isotipo(32), "sAndestral", menu);
        elemento.setImageAutoSize(true);
        elemento.addActionListener(e -> marco.setVisible(true));
        try {
            SystemTray.getSystemTray().add(elemento);
            icono = elemento;
            return true;
        } catch (AWTException error) {
            return false;
        }
    }
}
