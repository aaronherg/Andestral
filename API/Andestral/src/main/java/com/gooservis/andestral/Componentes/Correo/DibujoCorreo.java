package com.gooservis.andestral.Componentes.Correo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;
import org.springframework.core.io.ClassPathResource;

public final class DibujoCorreo {
    public static final int ANCHO = 600;
    private static final int ESCALA = 2;
    private static final int MARGEN = 62;
    private static final Color PAPEL = new Color(0xF5F1E6);
    private static final Color TINTA = new Color(0x2B2B30);
    private static final Color SUAVE = new Color(0x6E6C66);
    private static final Font KALAM = fuente("kalam_bold.ttf");
    private static final Font MANO = fuente("patrick_hand.ttf");
    private static final BufferedImage LOGO = logo();

    private final Graphics2D g;
    private final Random azar;
    private int y;

    private DibujoCorreo(Graphics2D g, long semilla) {
        this.g = g;
        this.azar = new Random(semilla);
    }

    private static Font fuente(String archivo) {
        try (InputStream entrada = new ClassPathResource("plantillas-correo/" + archivo).getInputStream()) {
            return Font.createFont(Font.TRUETYPE_FONT, entrada);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        } catch (FontFormatException error) {
            throw new IllegalStateException(error);
        }
    }

    private static BufferedImage logo() {
        try (InputStream entrada = new ClassPathResource("plantillas-correo/logo.png").getInputStream()) {
            return ImageIO.read(entrada);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    public static byte[] dibujar(Carta carta) {
        BufferedImage medida = new BufferedImage(ANCHO * ESCALA, 2600 * ESCALA, BufferedImage.TYPE_INT_ARGB);
        int alto = pintar(medida, carta, 2600);
        BufferedImage hoja = new BufferedImage(ANCHO * ESCALA, alto * ESCALA, BufferedImage.TYPE_INT_ARGB);
        pintar(hoja, carta, alto);
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            ImageIO.write(hoja, "png", salida);
            return salida.toByteArray();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private static int pintar(BufferedImage lienzo, Carta carta, int alto) {
        Graphics2D g = lienzo.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.scale(ESCALA, ESCALA);
        try {
            return new DibujoCorreo(g, carta.titulo().hashCode()).componer(carta, alto);
        } finally {
            g.dispose();
        }
    }

    private int componer(Carta carta, int alto) {
        papel(alto);
        Color acento = new Color(carta.color());
        contorno(18, 18, ANCHO - 36, alto - 36, 30, TINTA, 2.2f);

        int anchoLogo = 132;
        int altoLogo = LOGO.getHeight() * anchoLogo / LOGO.getWidth();
        g.drawImage(LOGO, (ANCHO - anchoLogo) / 2, 42, anchoLogo, altoLogo, null);
        y = 42 + altoLogo + 26;
        centrar("ANDESTRAL", KALAM.deriveFont(17f), SUAVE);
        y += 36;

        Font etiqueta = MANO.deriveFont(16f);
        int anchoEtiqueta = g.getFontMetrics(etiqueta).stringWidth(carta.etiqueta()) + 36;
        contorno((ANCHO - anchoEtiqueta) / 2, y - 21, anchoEtiqueta, 31, 15, acento, 1.6f);
        centrar(carta.etiqueta(), etiqueta, acento);
        y += 56;

        Font titulo = KALAM.deriveFont(38f);
        for (String linea : partir(carta.titulo(), titulo, ANCHO - 2 * MARGEN)) {
            centrar(linea, titulo, TINTA);
            y += 46;
        }
        y -= 34;
        trazo(ANCHO / 2 - 90, y, ANCHO / 2 + 90, y - 2, acento, 3f);
        trazo(ANCHO / 2 - 60, y + 5, ANCHO / 2 + 72, y + 4, acento, 1.4f);
        y += 40;

        for (Carta.Bloque bloque : carta.bloques()) {
            if (bloque instanceof Carta.Parrafo parrafo) parrafo(parrafo.texto());
            else if (bloque instanceof Carta.Codigo codigo) codigo(codigo.cifras(), acento);
            else if (bloque instanceof Carta.Paso paso) paso(paso, acento);
            else if (bloque instanceof Carta.Recuadro recuadro) recuadro(recuadro.texto());
        }

        y += 10;
        discontinua(MARGEN, y, ANCHO - MARGEN);
        y += 30;
        Font pie = MANO.deriveFont(15f);
        for (String linea : partir(carta.nota() + "\nNunca te pediremos tu contraseña por correo.", pie, ANCHO - 2 * MARGEN)) {
            centrar(linea, pie, SUAVE);
            y += 21;
        }
        y += 14;
        centrar("Tu equipo, siempre en la mesa.", KALAM.deriveFont(15f), TINTA);
        return y + 46;
    }

    private void papel(int alto) {
        Shape tarjeta = boceto(18, 18, ANCHO - 36, alto - 36, 30);
        g.setColor(PAPEL);
        g.fill(tarjeta);
        Graphics2D grano = (Graphics2D) g.create();
        grano.clip(tarjeta);
        Random puntos = new Random(7);
        for (int i = 0; i < ANCHO * alto / 700; i++) {
            grano.setColor(new Color(90, 84, 70, 18 + puntos.nextInt(34)));
            grano.fillOval(puntos.nextInt(ANCHO), puntos.nextInt(alto), 1 + puntos.nextInt(2), 1 + puntos.nextInt(2));
        }
        grano.dispose();
    }

    private double temblor(double fuerza) {
        return (azar.nextDouble() - 0.5) * 2 * fuerza;
    }

    private Shape boceto(double x, double yy, double ancho, double alto, double radio) {
        double r = Math.min(radio, Math.min(ancho, alto) / 2);
        Path2D.Double camino = new Path2D.Double();
        camino.moveTo(x + r + temblor(2), yy + temblor(1.6));
        camino.curveTo(x + ancho * 0.35, yy + temblor(2.6), x + ancho * 0.7, yy + temblor(2.6), x + ancho - r + temblor(2), yy + temblor(1.6));
        camino.quadTo(x + ancho + temblor(1.5), yy + temblor(1.5), x + ancho + temblor(1.6), yy + r);
        camino.curveTo(x + ancho + temblor(2.6), yy + alto * 0.35, x + ancho + temblor(2.6), yy + alto * 0.7, x + ancho + temblor(1.6), yy + alto - r);
        camino.quadTo(x + ancho + temblor(1.5), yy + alto + temblor(1.5), x + ancho - r, yy + alto + temblor(1.6));
        camino.curveTo(x + ancho * 0.65, yy + alto + temblor(2.6), x + ancho * 0.3, yy + alto + temblor(2.6), x + r, yy + alto + temblor(1.6));
        camino.quadTo(x + temblor(1.5), yy + alto + temblor(1.5), x + temblor(1.6), yy + alto - r);
        camino.curveTo(x + temblor(2.6), yy + alto * 0.65, x + temblor(2.6), yy + alto * 0.3, x + temblor(1.6), yy + r);
        camino.quadTo(x + temblor(1.5), yy + temblor(1.5), x + r + 6, yy + temblor(1.6));
        return camino;
    }

    private void contorno(double x, double yy, double ancho, double alto, double radio, Color color, float grosor) {
        g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(color);
        g.draw(boceto(x, yy, ancho, alto, radio));
        g.setStroke(new BasicStroke(grosor * 0.55f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 120));
        g.draw(boceto(x + temblor(1.4), yy + temblor(1.4), ancho, alto, radio));
    }

    private void sombreado(double x, double yy, double ancho, double alto, double radio, Color color) {
        Graphics2D copia = (Graphics2D) g.create();
        copia.clip(boceto(x, yy, ancho, alto, radio));
        copia.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        copia.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 42));
        for (double i = -alto; i < ancho; i += 6) {
            copia.draw(new java.awt.geom.Line2D.Double(x + i + temblor(1), yy + alto, x + i + alto + temblor(1), yy));
        }
        copia.dispose();
    }

    private void trazo(double x1, double y1, double x2, double y2, Color color, float grosor) {
        g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(color);
        Path2D.Double camino = new Path2D.Double();
        camino.moveTo(x1, y1);
        camino.curveTo(x1 + (x2 - x1) * 0.3, y1 + temblor(4), x1 + (x2 - x1) * 0.7, y2 + temblor(4), x2, y2);
        g.draw(camino);
    }

    private void discontinua(int desde, int altura, int hasta) {
        for (int x = desde; x < hasta - 6; x += 15) trazo(x, altura + temblor(1), x + 8, altura + temblor(1), new Color(0xA9A391), 1.6f);
    }

    private void centrar(String texto, Font fuente, Color color) {
        g.setFont(fuente);
        g.setColor(color);
        g.drawString(texto, (float) ((ANCHO - g.getFontMetrics().getStringBounds(texto, g).getWidth()) / 2), y);
    }

    private void escribir(String texto, Font fuente, Color color, int x, int altura) {
        g.setFont(fuente);
        g.setColor(color);
        g.drawString(texto, x, altura);
    }

    private List<String> partir(String texto, Font fuente, int ancho) {
        FontMetrics medidas = g.getFontMetrics(fuente);
        List<String> lineas = new ArrayList<>();
        for (String parrafo : texto.split("\n")) {
            StringBuilder linea = new StringBuilder();
            for (String palabra : parrafo.split(" ")) {
                while (medidas.stringWidth(palabra) > ancho) {
                    int corte = palabra.length() - 1;
                    while (corte > 1 && medidas.stringWidth(palabra.substring(0, corte)) > ancho) corte--;
                    if (linea.length() > 0) lineas.add(linea.toString());
                    linea.setLength(0);
                    lineas.add(palabra.substring(0, corte));
                    palabra = palabra.substring(corte);
                }
                String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
                if (medidas.stringWidth(prueba) > ancho) {
                    lineas.add(linea.toString());
                    linea.setLength(0);
                    linea.append(palabra);
                } else {
                    linea.setLength(0);
                    linea.append(prueba);
                }
            }
            lineas.add(linea.toString());
        }
        return lineas;
    }

    private void parrafo(String texto) {
        Font fuente = MANO.deriveFont(20f);
        for (String linea : partir(texto, fuente, ANCHO - 2 * MARGEN)) {
            centrar(linea, fuente, TINTA);
            y += 28;
        }
        y += 12;
    }

    private void codigo(String cifras, Color acento) {
        int caja = 56;
        int espacio = 12;
        int x = (ANCHO - (cifras.length() * caja + (cifras.length() - 1) * espacio)) / 2;
        Font fuente = KALAM.deriveFont(36f);
        for (char cifra : cifras.toCharArray()) {
            g.setColor(new Color(0xFBF9F2));
            g.fill(boceto(x, y - 8, caja, 70, 14));
            sombreado(x, y + 34, caja, 28, 12, acento);
            contorno(x, y - 8, caja, 70, 14, TINTA, 2f);
            g.setFont(fuente);
            int ancho = g.getFontMetrics().charWidth(cifra);
            escribir(String.valueOf(cifra), fuente, TINTA, x + (caja - ancho) / 2, y + 42);
            x += caja + espacio;
        }
        y += 102;
    }

    private void paso(Carta.Paso paso, Color acento) {
        Font titulo = KALAM.deriveFont(19f);
        Font detalle = MANO.deriveFont(18f);
        List<String> lineas = partir(paso.detalle(), detalle, ANCHO - 2 * MARGEN - 66);
        sombreado(MARGEN, y - 12, 44, 44, 22, acento);
        contorno(MARGEN, y - 12, 44, 44, 22, TINTA, 1.8f);
        g.setFont(titulo);
        escribir(paso.numero(), titulo, TINTA, MARGEN + 22 - g.getFontMetrics().stringWidth(paso.numero()) / 2, y + 17);
        escribir(paso.titulo(), titulo, TINTA, MARGEN + 62, y + 6);
        int altura = y + 30;
        for (String linea : lineas) {
            escribir(linea, detalle, SUAVE, MARGEN + 62, altura);
            altura += 23;
        }
        y = altura + 26;
    }

    private void recuadro(String texto) {
        Font fuente = MANO.deriveFont(18f);
        List<String> lineas = partir(texto, fuente, ANCHO - 2 * MARGEN - 44);
        int alto = lineas.size() * 25 + 30;
        g.setColor(new Color(0xFBF9F2));
        g.fill(boceto(MARGEN, y - 6, ANCHO - 2 * MARGEN, alto, 18));
        contorno(MARGEN, y - 6, ANCHO - 2 * MARGEN, alto, 18, TINTA, 1.8f);
        int altura = y + 24;
        for (String linea : lineas) {
            escribir(linea, fuente, TINTA, MARGEN + 22, altura);
            altura += 25;
        }
        y += alto + 24;
    }
}
