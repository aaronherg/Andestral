package com.gooservis.sandestral;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Random;
import javax.imageio.ImageIO;

public final class Tema {
    public static final Color PAPEL = new Color(0xF5F1E6);
    public static final Color HOJA = new Color(0xFBF9F2);
    public static final Color TINTA = new Color(0x2B2B30);
    public static final Color SUAVE = new Color(0x6E6C66);
    public static final Color APAGADO = new Color(0x9B978A);
    public static final Color VERDE = new Color(0x3E7A4E);
    public static final Color ROJO = new Color(0xB0433A);
    public static final Color AZUL = new Color(0x35609A);
    public static final Color NARANJA = new Color(0xB06A2C);
    private static final Font KALAM = fuente("kalam_bold.ttf");
    private static final Font MANO = fuente("patrick_hand.ttf");
    private static final BufferedImage LOGO = logo();

    private Tema() {
    }

    private static Font fuente(String archivo) {
        try (InputStream entrada = Tema.class.getResourceAsStream("/sandestral/" + archivo)) {
            return Font.createFont(Font.TRUETYPE_FONT, entrada);
        } catch (Exception error) {
            return new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        }
    }

    private static BufferedImage logo() {
        try (InputStream entrada = Tema.class.getResourceAsStream("/sandestral/logotipo_clean.png")) {
            return ImageIO.read(entrada);
        } catch (Exception error) {
            return new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        }
    }

    public static Font titulo(float tamano) {
        return KALAM.deriveFont(tamano);
    }

    public static Font texto(float tamano) {
        return MANO.deriveFont(tamano);
    }

    public static BufferedImage isotipo(int lado) {
        BufferedImage imagen = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = suave(imagen.createGraphics());
        double escala = Math.min((double) lado / LOGO.getWidth(), (double) lado / LOGO.getHeight());
        int ancho = (int) Math.round(LOGO.getWidth() * escala);
        int alto = (int) Math.round(LOGO.getHeight() * escala);
        g.drawImage(LOGO.getScaledInstance(ancho, alto, java.awt.Image.SCALE_SMOOTH), (lado - ancho) / 2, (lado - alto) / 2, null);
        g.dispose();
        return imagen;
    }

    public static Graphics2D suave(Graphics g) {
        Graphics2D d = (Graphics2D) g.create();
        d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return d;
    }

    public static Color alfa(Color color, int alfa) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alfa);
    }

    public static Shape boceto(double x, double y, double ancho, double alto, double radio, long semilla) {
        Random azar = new Random(semilla);
        double r = Math.min(radio, Math.min(ancho, alto) / 2);
        Path2D.Double camino = new Path2D.Double();
        camino.moveTo(x + r, y + t(azar, 1.1));
        camino.curveTo(x + ancho * 0.35, y + t(azar, 1.6), x + ancho * 0.7, y + t(azar, 1.6), x + ancho - r, y + t(azar, 1.1));
        camino.quadTo(x + ancho + t(azar, 1), y + t(azar, 1), x + ancho + t(azar, 1.1), y + r);
        camino.curveTo(x + ancho + t(azar, 1.6), y + alto * 0.35, x + ancho + t(azar, 1.6), y + alto * 0.7, x + ancho + t(azar, 1.1), y + alto - r);
        camino.quadTo(x + ancho + t(azar, 1), y + alto + t(azar, 1), x + ancho - r, y + alto + t(azar, 1.1));
        camino.curveTo(x + ancho * 0.65, y + alto + t(azar, 1.6), x + ancho * 0.3, y + alto + t(azar, 1.6), x + r, y + alto + t(azar, 1.1));
        camino.quadTo(x + t(azar, 1), y + alto + t(azar, 1), x + t(azar, 1.1), y + alto - r);
        camino.curveTo(x + t(azar, 1.6), y + alto * 0.65, x + t(azar, 1.6), y + alto * 0.3, x + t(azar, 1.1), y + r);
        camino.quadTo(x + t(azar, 1), y + t(azar, 1), x + r + 4, y + t(azar, 1.1));
        return camino;
    }

    private static double t(Random azar, double fuerza) {
        return (azar.nextDouble() - 0.5) * 2 * fuerza;
    }

    public static BasicStroke lapiz(float grosor) {
        return new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    public static void contorno(Graphics2D g, double x, double y, double ancho, double alto, double radio, Color color, float grosor, long semilla) {
        g.setStroke(lapiz(grosor));
        g.setColor(color);
        g.draw(boceto(x, y, ancho, alto, radio, semilla));
        g.setStroke(lapiz(grosor * 0.55f));
        g.setColor(alfa(color, Math.min(110, color.getAlpha())));
        g.draw(boceto(x + 0.6, y + 0.7, ancho - 0.6, alto - 0.8, radio + 2, semilla + 31));
    }

    public static void rayado(Graphics2D g, Shape forma, Color color) {
        Graphics2D copia = (Graphics2D) g.create();
        copia.clip(forma);
        copia.setStroke(lapiz(1f));
        copia.setColor(color);
        java.awt.Rectangle zona = forma.getBounds();
        for (int i = -zona.height; i < zona.width; i += 5) {
            copia.draw(new Line2D.Double(zona.x + i, zona.y + zona.height, zona.x + i + zona.height, zona.y));
        }
        copia.dispose();
    }

    public static void grano(Graphics2D g, Shape forma, int ancho, int alto) {
        Graphics2D copia = (Graphics2D) g.create();
        copia.clip(forma);
        Random azar = new Random(7);
        for (int i = 0; i < ancho * alto / 650; i++) {
            copia.setColor(new Color(90, 84, 70, 16 + azar.nextInt(30)));
            copia.fillOval(azar.nextInt(Math.max(1, ancho)), azar.nextInt(Math.max(1, alto)), 1 + azar.nextInt(2), 1 + azar.nextInt(2));
        }
        copia.dispose();
    }
}
