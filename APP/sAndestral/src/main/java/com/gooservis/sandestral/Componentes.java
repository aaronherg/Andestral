package com.gooservis.sandestral;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Arc2D;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class Componentes {
    private Componentes() {
    }

    public static JLabel etiqueta(String texto, java.awt.Font fuente, Color color) {
        JLabel etiqueta = new JLabel(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D d = Tema.suave(g);
                super.paintComponent(d);
                d.dispose();
            }
        };
        etiqueta.setFont(fuente);
        etiqueta.setForeground(color);
        return etiqueta;
    }

    public static JPanel columna() {
        JPanel panel = new JPanel() {
            @Override
            protected void addImpl(Component c, Object restricciones, int indice) {
                if (c instanceof JComponent j) j.setAlignmentX(Component.LEFT_ALIGNMENT);
                super.addImpl(c, restricciones, indice);
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        return panel;
    }

    public static JComponent ajustar(JComponent componente) {
        componente.setMaximumSize(new Dimension(Integer.MAX_VALUE, componente.getPreferredSize().height));
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        return componente;
    }

    public static Component aire(int alto) {
        return Box.createVerticalStrut(alto);
    }

    public static class Tarjeta extends JPanel {
        private final long semilla;

        public Tarjeta(LayoutManager orden, long semilla, int arriba, int lado) {
            super(orden);
            this.semilla = semilla;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(arriba, lado, arriba, lado));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D d = Tema.suave(g);
            d.setColor(Tema.HOJA);
            d.fill(Tema.boceto(2, 2, getWidth() - 5, getHeight() - 5, 18, semilla));
            Tema.contorno(d, 2, 2, getWidth() - 5, getHeight() - 5, 18, Tema.TINTA, 1.6f, semilla);
            d.dispose();
        }
    }

    public static class Boton extends JButton {
        private final boolean principal;
        private boolean encima;

        public Boton(String texto, boolean principal, Trazos.Tipo icono, Runnable accion) {
            super(texto);
            this.principal = principal;
            setFont(Tema.titulo(15f));
            setForeground(principal ? Tema.HOJA : Tema.TINTA);
            if (icono != null) setIcon(new Trazos(icono, 17, principal ? Tema.HOJA : Tema.TINTA));
            setIconTextGap(7);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setMargin(new Insets(0, 0, 0, 0));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> accion.run());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D d = Tema.suave(g);
            var forma = Tema.boceto(2, 2, getWidth() - 5, getHeight() - 5, 16, getText().hashCode());
            d.setColor(principal ? (encima ? new Color(0x45454C) : Tema.TINTA) : (encima ? Color.WHITE : Tema.HOJA));
            d.fill(forma);
            if (principal) Tema.rayado(d, forma, new Color(255, 255, 255, 30));
            Tema.contorno(d, 2, 2, getWidth() - 5, getHeight() - 5, 16, Tema.TINTA, 1.7f, getText().hashCode());
            super.paintComponent(d);
            d.dispose();
        }
    }

    public static class Campo extends JTextField {
        public Campo(String valor) {
            super(valor);
            setFont(Tema.texto(18f));
            setForeground(Tema.TINTA);
            setCaretColor(Tema.TINTA);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D d = Tema.suave(g);
            d.setColor(Tema.HOJA);
            d.fill(Tema.boceto(2, 2, getWidth() - 5, getHeight() - 5, 14, 41));
            Tema.contorno(d, 2, 2, getWidth() - 5, getHeight() - 5, 14, hasFocus() ? Tema.AZUL : Tema.TINTA, 1.6f, 41);
            super.paintComponent(d);
            d.dispose();
        }
    }

    public static class Anillo extends JComponent {
        private Color color = Tema.APAGADO;
        private boolean girando;
        private int angulo;

        public Anillo() {
            setPreferredSize(new Dimension(58, 58));
            new javax.swing.Timer(40, e -> {
                if (!girando || !isShowing()) return;
                angulo = (angulo + 9) % 360;
                repaint();
            }).start();
        }

        public void estado(Color nuevo, boolean trabajando) {
            color = nuevo;
            girando = trabajando;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D d = Tema.suave(g);
            int lado = Math.min(getWidth(), getHeight()) - 6;
            d.setColor(Tema.alfa(color, 35));
            d.fill(new Ellipse2D.Double(3, 3, lado, lado));
            d.setColor(color);
            d.setStroke(Tema.lapiz(2.4f));
            if (girando) d.draw(new Arc2D.Double(3, 3, lado, lado, -angulo, 270, Arc2D.OPEN));
            else d.draw(Tema.boceto(3, 3, lado, lado, lado / 2.0, 11));
            d.drawImage(Tema.isotipo(34), 3 + (lado - 34) / 2, 3 + (lado - 34) / 2, null);
            d.dispose();
        }
    }

    public static class Interruptor extends JComponent {
        private boolean activo;

        public Interruptor(boolean inicial, Consumer<Boolean> cambio) {
            activo = inicial;
            setPreferredSize(new Dimension(48, 28));
            setMaximumSize(new Dimension(48, 28));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    activo = !activo;
                    repaint();
                    cambio.accept(activo);
                }
            });
        }

        public void fijar(boolean valor) {
            activo = valor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D d = Tema.suave(g);
            var riel = Tema.boceto(2, 4, 43, 20, 10, 17);
            d.setColor(activo ? Tema.alfa(Tema.VERDE, 60) : Tema.PAPEL);
            d.fill(riel);
            if (activo) Tema.rayado(d, riel, Tema.alfa(Tema.VERDE, 130));
            Tema.contorno(d, 2, 4, 43, 20, 10, Tema.TINTA, 1.5f, 17);
            int x = activo ? 25 : 3;
            d.setColor(Tema.HOJA);
            d.fill(new Ellipse2D.Double(x, 4, 20, 20));
            Tema.contorno(d, x, 4, 20, 20, 10, Tema.TINTA, 1.5f, 23);
            d.dispose();
        }
    }

    public static JPanel fila(Trazos.Tipo icono, Color color, String titulo, String detalle, JComponent final_, Runnable alPulsar) {
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setOpaque(false);
        fila.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
        JLabel marca = new JLabel(new Trazos(icono, 24, color));
        marca.setPreferredSize(new Dimension(30, 30));
        fila.add(marca, BorderLayout.WEST);
        JPanel textos = columna();
        textos.add(etiqueta(titulo, Tema.titulo(14.5f), Tema.TINTA));
        JLabel segundo = etiqueta(detalle, Tema.texto(14.5f), Tema.SUAVE);
        segundo.setToolTipText(detalle);
        segundo.setMinimumSize(new Dimension(10, 18));
        textos.add(segundo);
        fila.add(textos, BorderLayout.CENTER);
        if (final_ != null) {
            JPanel caja = new JPanel(new java.awt.GridBagLayout());
            caja.setOpaque(false);
            caja.add(final_);
            fila.add(caja, BorderLayout.EAST);
        }
        if (alPulsar != null) {
            fila.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            fila.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    alPulsar.run();
                }
            });
        }
        return (JPanel) ajustar(fila);
    }

    public static JComponent separador() {
        JComponent linea = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D d = Tema.suave(g);
                d.setStroke(Tema.lapiz(1.2f));
                d.setColor(Tema.alfa(Tema.APAGADO, 150));
                for (int x = 10; x < getWidth() - 14; x += 11) d.drawLine(x, 1, x + 5, 1);
                d.dispose();
            }
        };
        linea.setPreferredSize(new Dimension(10, 3));
        return ajustar(linea);
    }

    public static JComponent dato(String numero, String texto) {
        JPanel caja = columna();
        JLabel cifra = etiqueta(numero, Tema.titulo(21f), Tema.TINTA);
        JLabel nombre = etiqueta(texto, Tema.texto(13.5f), Tema.SUAVE);
        caja.add(cifra);
        caja.add(nombre);
        cifra.setAlignmentX(Component.CENTER_ALIGNMENT);
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        return caja;
    }

    public static String recortar(FontMetrics medidas, String texto, int ancho) {
        if (medidas.stringWidth(texto) <= ancho) return texto;
        String resto = texto;
        while (resto.length() > 4 && medidas.stringWidth("…" + resto) > ancho) resto = resto.substring(1);
        return "…" + resto;
    }
}
