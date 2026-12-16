package com.gooservis.sandestral;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;

public final class Trazos implements Icon {
    public enum Tipo {
        CARPETA, CHISPA, TERMINAL, ENCENDER, CERRAR, MINIMIZAR, CHEVRON, MAS, PAUSA, SEGUIR, SALIR, CHECK, ENLACE
    }

    private final Tipo tipo;
    private final int lado;
    private final Color color;

    public Trazos(Tipo tipo, int lado, Color color) {
        this.tipo = tipo;
        this.lado = lado;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return lado;
    }

    @Override
    public int getIconHeight() {
        return lado;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D d = Tema.suave(g);
        d.translate(x, y);
        d.scale(lado / 24.0, lado / 24.0);
        d.setColor(color);
        d.setStroke(Tema.lapiz(1.8f));
        switch (tipo) {
            case CARPETA -> {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(3, 7);
                p.lineTo(9.5, 6.6);
                p.lineTo(11.5, 9);
                p.lineTo(21, 8.8);
                p.lineTo(20.6, 19);
                p.lineTo(3.4, 19.3);
                p.closePath();
                d.draw(p);
            }
            case CHISPA -> {
                d.draw(new Line2D.Double(12, 3, 12.3, 9));
                d.draw(new Line2D.Double(12, 15, 11.8, 21));
                d.draw(new Line2D.Double(3, 12, 9, 11.7));
                d.draw(new Line2D.Double(15, 12, 21, 12.3));
                d.draw(new Line2D.Double(6, 6, 9, 9));
                d.draw(new Line2D.Double(15, 15, 18, 18));
                d.draw(new Line2D.Double(18, 6, 15, 9));
                d.draw(new Line2D.Double(9, 15, 6, 18));
            }
            case TERMINAL -> {
                d.draw(Tema.boceto(3, 5, 18, 14, 4, 3));
                d.draw(new Line2D.Double(7, 10, 10, 12.2));
                d.draw(new Line2D.Double(10, 12.2, 7, 14.5));
                d.draw(new Line2D.Double(12.5, 15, 17, 15));
            }
            case ENCENDER -> {
                d.draw(new Arc2D.Double(5, 5.5, 14, 14, 125, 290, Arc2D.OPEN));
                d.draw(new Line2D.Double(12, 3, 12, 11));
            }
            case CERRAR -> {
                d.draw(new Line2D.Double(6, 6.4, 18, 17.6));
                d.draw(new Line2D.Double(17.6, 6, 6.4, 18));
            }
            case MINIMIZAR -> d.draw(new Line2D.Double(5.5, 13, 18.5, 12.6));
            case CHEVRON -> {
                d.draw(new Line2D.Double(6, 9.5, 12, 15));
                d.draw(new Line2D.Double(12, 15, 18, 9));
            }
            case MAS -> {
                for (int i = 0; i < 3; i++) d.fill(new Ellipse2D.Double(4 + i * 6.5, 10.5, 3, 3));
            }
            case PAUSA -> {
                d.draw(new Line2D.Double(9, 6, 9.3, 18));
                d.draw(new Line2D.Double(15, 6.2, 14.8, 18));
            }
            case SEGUIR -> {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(8, 5.5);
                p.lineTo(19, 12);
                p.lineTo(8.2, 18.5);
                p.closePath();
                d.draw(p);
            }
            case SALIR -> {
                d.draw(new Line2D.Double(10, 12, 21, 11.8));
                d.draw(new Line2D.Double(17, 8, 21, 11.8));
                d.draw(new Line2D.Double(21, 11.8, 17, 16));
                d.draw(new Line2D.Double(13, 4, 4, 4.4));
                d.draw(new Line2D.Double(4, 4.4, 4.2, 20));
                d.draw(new Line2D.Double(4.2, 20, 13, 19.6));
            }
            case CHECK -> {
                d.draw(new Line2D.Double(5, 12.5, 10, 17.5));
                d.draw(new Line2D.Double(10, 17.5, 19.5, 6.5));
            }
            case ENLACE -> {
                d.draw(Tema.boceto(2.5, 9, 11, 7, 3.5, 5));
                d.draw(Tema.boceto(10.5, 8.5, 11, 7, 3.5, 9));
            }
        }
        d.dispose();
    }
}
