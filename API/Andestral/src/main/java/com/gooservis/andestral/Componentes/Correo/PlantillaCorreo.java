package com.gooservis.andestral.Componentes.Correo;

import java.util.ArrayList;
import java.util.List;

public final class PlantillaCorreo {
    private static final int VERDE = 0x3E7A4E;
    private static final int AZUL = 0x35609A;
    private static final int NARANJA = 0xB06A2C;

    private PlantillaCorreo() {
    }

    public static Carta codigo(String titulo, String codigo) {
        return new Carta("Verificación", AZUL, titulo, List.of(
                new Carta.Parrafo("Escribe este código en la aplicación:"),
                new Carta.Codigo(codigo),
                new Carta.Parrafo("Vence en 10 minutos.")),
                "Si no pediste este código, ignora este correo.");
    }

    public static Carta bienvenida(String nombre) {
        return new Carta("Bienvenida", VERDE, "Te damos la bienvenida", List.of(
                new Carta.Parrafo("Hola " + nombre + ", tu mesa de trabajo ya está lista."),
                new Carta.Paso("1", "Conecta un motor", "Pon tu API key de Anthropic u OpenAI en Motores."),
                new Carta.Paso("2", "Vincula tu equipo", "Abre sAndestral y escribe el código de Estaciones."),
                new Carta.Paso("3", "Crea un proyecto", "Suma a tus agentes y empieza a conversar.")),
                "Recibes este correo porque creaste una cuenta en Andestral.");
    }

    public static Carta aviso(String etiqueta, String titulo, String mensaje, String detalle) {
        List<Carta.Bloque> bloques = new ArrayList<>();
        bloques.add(new Carta.Parrafo(mensaje));
        if (detalle != null && !detalle.isBlank()) bloques.add(new Carta.Recuadro(detalle.length() > 900 ? detalle.substring(0, 900) + "…" : detalle));
        return new Carta(etiqueta, NARANJA, titulo, bloques, "Puedes cambiar estos avisos en Mi perfil → Ajustes.");
    }
}
