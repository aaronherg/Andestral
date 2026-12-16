package com.gooservis.andestral.Componentes.Correo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.CubicCurve2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.springframework.core.io.ClassPathResource;

public final class DibujoCorreo {
    public static final int ANCHO_TITULO = 460;
    private static final int ESCALA = 2;
    private static final Color TINTA = new Color(0x2B2B30);
    private static final Font KALAM = fuente();

    private DibujoCorreo() {
    }

    private static Font fuente() {
        try (InputStream entrada = new ClassPathResource("plantillas-correo/kalam_bold.ttf").getInputStream()) {
            return Font.createFont(Font.TRUETYPE_FONT, entrada);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        } catch (FontFormatException error) {
            throw new IllegalStateException(error);
        }
    }

    public static byte[] titulo(String texto, int color) {
        Font fuente = KALAM.deriveFont(34f);
        BufferedImage medida = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D regla = medida.createGraphics();
        FontMetrics medidas = regla.getFontMetrics(fuente);
        regla.dispose();
        List<String> lineas = new ArrayList<>();
        StringBuilder linea = new StringBuilder();
        for (String palabra : texto.split(" ")) {
            if (linea.length() > 0 && medidas.stringWidth(linea + " " + palabra) > ANCHO_TITULO - 20) {
                lineas.add(linea.toString());
                linea.setLength(0);
            }
            linea.append(linea.length() == 0 ? "" : " ").append(palabra);
        }
        lineas.add(linea.toString());
        int alto = lineas.size() * 44 + 22;
        BufferedImage lienzo = new BufferedImage(ANCHO_TITULO * ESCALA, alto * ESCALA, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = lienzo.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.scale(ESCALA, ESCALA);
        g.setFont(fuente);
        g.setColor(TINTA);
        int y = 34;
        for (String parte : lineas) {
            g.drawString(parte, (float) ((ANCHO_TITULO - g.getFontMetrics().getStringBounds(parte, g).getWidth()) / 2), y);
            y += 44;
        }
        g.setColor(new Color(color));
        int base = alto - 10;
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new CubicCurve2D.Double(ANCHO_TITULO / 2d - 90, base, ANCHO_TITULO / 2d - 36, base - 3, ANCHO_TITULO / 2d + 30, base + 2, ANCHO_TITULO / 2d + 90, base - 2));
        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new CubicCurve2D.Double(ANCHO_TITULO / 2d - 60, base + 6, ANCHO_TITULO / 2d - 20, base + 4, ANCHO_TITULO / 2d + 34, base + 7, ANCHO_TITULO / 2d + 72, base + 4));
        g.dispose();
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            ImageIO.write(lienzo, "png", salida);
            return salida.toByteArray();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }
}
