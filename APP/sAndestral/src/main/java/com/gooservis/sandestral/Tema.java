package com.gooservis.sandestral;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.InputStream;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;

public final class Tema {
    public static final Color PAPEL = new Color(0xF5F1E6);
    public static final Color HOJA = new Color(0xFBF9F2);
    public static final Color TINTA = new Color(0x2B2B30);
    public static final Color SUAVE = new Color(0x6E6C66);
    public static final Color VERDE = new Color(0x3E7A4E);
    public static final Color ROJO = new Color(0xB0433A);
    public static final Font TITULO = fuente("kalam_bold.ttf", 26f);
    public static final Font TEXTO = fuente("patrick_hand.ttf", 17f);
    public static final Font CHICA = TEXTO.deriveFont(15f);

    private Tema() {
    }

    private static Font fuente(String archivo, float tamano) {
        try (InputStream entrada = Tema.class.getResourceAsStream("/sandestral/" + archivo)) {
            return Font.createFont(Font.TRUETYPE_FONT, entrada).deriveFont(tamano);
        } catch (Exception error) {
            return new Font(Font.SANS_SERIF, Font.PLAIN, Math.round(tamano));
        }
    }

    public static Border lapiz(int margen) {
        return BorderFactory.createCompoundBorder(new AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int ancho, int alto) {
                Graphics2D d = (Graphics2D) g.create();
                d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                d.setColor(TINTA);
                d.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                d.drawRoundRect(x + 1, y + 1, ancho - 4, alto - 4, 16, 14);
                d.setColor(new Color(43, 43, 48, 90));
                d.drawRoundRect(x + 2, y + 2, ancho - 4, alto - 4, 14, 17);
                d.dispose();
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(3, 3, 3, 3);
            }
        }, BorderFactory.createEmptyBorder(margen, margen + 4, margen, margen + 4));
    }

    public static JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente);
        etiqueta.setForeground(color);
        return etiqueta;
    }

    public static JButton boton(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setFont(TEXTO);
        boton.setForeground(TINTA);
        boton.setBorder(lapiz(5));
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    public static JTextField campo(String valor) {
        JTextField campo = new JTextField(valor, 24);
        campo.setFont(TEXTO);
        campo.setForeground(TINTA);
        campo.setBackground(HOJA);
        campo.setBorder(lapiz(5));
        return campo;
    }
}
