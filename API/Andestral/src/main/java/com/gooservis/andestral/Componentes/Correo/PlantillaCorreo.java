package com.gooservis.andestral.Componentes.Correo;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.util.HtmlUtils;

public final class PlantillaCorreo {
    private static final String BASE = cargar();
    private static final String TINTA = "#2b2b30";
    private static final String VERDE = "#3e7a4e";
    private static final String AZUL = "#35609a";
    private static final String NARANJA = "#b06a2c";

    private PlantillaCorreo() {
    }

    private static String cargar() {
        try (InputStream entrada = new ClassPathResource("plantillas-correo/base.html").getInputStream()) {
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private static String escapar(String valor) {
        return HtmlUtils.htmlEscape(valor == null ? "" : valor, "UTF-8");
    }

    private static String armar(String etiqueta, String color, String titulo, String adelanto, String contenido, String nota) {
        return BASE.replace("{{color}}", color)
                .replace("{{etiqueta}}", escapar(etiqueta))
                .replace("{{titulo}}", escapar(titulo))
                .replace("{{adelanto}}", escapar(adelanto))
                .replace("{{nota}}", escapar(nota))
                .replace("{{anio}}", String.valueOf(Year.now().getValue()))
                .replace("{{contenido}}", contenido);
    }

    public static String codigo(String titulo, String codigo) {
        StringBuilder cifras = new StringBuilder("<p style=\"margin:0 0 18px\">Escribe este código en la aplicación:</p>"
                + "<table role=\"presentation\" cellpadding=\"0\" cellspacing=\"6\" style=\"margin:0 auto\"><tr>");
        for (char cifra : codigo.toCharArray()) {
            cifras.append("<td class=\"cifra\" width=\"48\" height=\"60\" align=\"center\" valign=\"middle\" bgcolor=\"#ffffff\" "
                    + "style=\"width:48px;height:60px;background:#ffffff;border:2px solid #2b2b30;border-radius:12px 16px 11px 15px;"
                    + "font:700 30px 'Segoe Print','Comic Sans MS',Georgia,serif;color:#2b2b30\">").append(cifra).append("</td>");
        }
        cifras.append("</tr></table><p style=\"margin:18px 0 0;font-size:14px;color:#6e6c66\">Vence en <strong>10 minutos</strong>.</p>");
        return armar("Verificación", AZUL, titulo, "Tu código de Andestral", cifras.toString(), "Si no pediste este código, ignora este correo.");
    }

    public static String bienvenida(String nombre) {
        String contenido = "<p style=\"margin:0 0 14px\">Hola <strong>" + escapar(nombre) + "</strong>, tu mesa de trabajo ya está lista.</p>"
                + paso("1", "Conecta un motor", "Pon tu API key de Anthropic u OpenAI en Motores.")
                + paso("2", "Vincula tu equipo", "Abre sAndestral y escribe el código de Estaciones.")
                + paso("3", "Crea un proyecto", "Suma a tus agentes y empieza a conversar.");
        return armar("Bienvenida", VERDE, "Te damos la bienvenida", "Tu equipo te espera", contenido, "Recibes este correo porque creaste una cuenta en Andestral.");
    }

    private static String paso(String numero, String titulo, String detalle) {
        return "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin-top:10px\"><tr>"
                + "<td width=\"40\" height=\"40\" align=\"center\" valign=\"middle\" style=\"width:40px;height:40px;border:2px solid #2b2b30;border-radius:50%;font:700 17px 'Segoe Print',Georgia,serif;color:#2b2b30\">" + numero + "</td>"
                + "<td align=\"left\" style=\"padding-left:14px;font-size:14px;line-height:1.5\"><strong style=\"color:#2b2b30\">" + titulo + "</strong><br>" + detalle + "</td></tr></table>";
    }

    public static String aviso(String etiqueta, String titulo, String mensaje, String detalle) {
        String contenido = "<p style=\"margin:0\">" + escapar(mensaje) + "</p>"
                + (detalle == null || detalle.isBlank() ? "" : "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin-top:18px\"><tr>"
                + "<td align=\"left\" style=\"padding:16px 20px;border:1.5px solid " + TINTA + ";border-radius:14px 18px 13px 17px;background:#ffffff;font-size:14px;line-height:1.6\">"
                + escapar(detalle).replace("\n", "<br>") + "</td></tr></table>");
        return armar(etiqueta, NARANJA, titulo, mensaje, contenido, "Puedes cambiar estos avisos en Mi perfil → Ajustes.");
    }
}
