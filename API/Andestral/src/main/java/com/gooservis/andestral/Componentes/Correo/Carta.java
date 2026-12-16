package com.gooservis.andestral.Componentes.Correo;

import java.util.List;

public record Carta(String etiqueta, int color, String titulo, List<Bloque> bloques, String nota) {

    public sealed interface Bloque permits Parrafo, Codigo, Paso, Recuadro {
    }

    public record Parrafo(String texto) implements Bloque {
    }

    public record Codigo(String cifras) implements Bloque {
    }

    public record Paso(String numero, String titulo, String detalle) implements Bloque {
    }

    public record Recuadro(String texto) implements Bloque {
    }

    public String enTexto() {
        StringBuilder texto = new StringBuilder(titulo);
        for (Bloque bloque : bloques) {
            texto.append(". ");
            if (bloque instanceof Parrafo p) texto.append(p.texto());
            else if (bloque instanceof Codigo c) texto.append("Código: ").append(c.cifras());
            else if (bloque instanceof Paso p) texto.append(p.titulo()).append(": ").append(p.detalle());
            else if (bloque instanceof Recuadro r) texto.append(r.texto());
        }
        return texto.append(". ").append(nota).toString();
    }
}
