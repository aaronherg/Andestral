package com.gooservis.andestral.Componentes.Correo;

import java.time.Year;
import org.springframework.web.util.HtmlUtils;

public final class HtmlCorreo {
    private static final String LOGO = "https://raw.githubusercontent.com/aaronherg/aaronherg/refs/heads/main/recursos/andestral_logo.png";
    private static final String MANO = "font-family:'Patrick Hand','Segoe Print','Comic Sans MS','Comic Neue',-apple-system,'Segoe UI',Roboto,sans-serif";
    private static final String TRAZO_A = "border-radius:255px 18px 225px 18px/18px 225px 18px 255px";
    private static final String TRAZO_B = "border-radius:18px 225px 18px 255px/255px 18px 225px 18px";
    private static final String HOJA = "border-radius:34px 22px 38px 20px/22px 36px 20px 34px";

    private HtmlCorreo() {
    }

    private static String escapar(String valor) {
        return HtmlUtils.htmlEscape(valor == null ? "" : valor, "UTF-8");
    }

    public static String armar(Carta carta, String titulo) {
        String acento = String.format("#%06x", carta.color());
        StringBuilder cuerpo = new StringBuilder();
        for (Carta.Bloque bloque : carta.bloques()) {
            if (bloque instanceof Carta.Parrafo p) cuerpo.append(parrafo(p.texto()));
            else if (bloque instanceof Carta.Codigo c) cuerpo.append(codigo(c.cifras()));
            else if (bloque instanceof Carta.Paso p) cuerpo.append(paso(p, acento));
            else if (bloque instanceof Carta.Recuadro r) cuerpo.append(recuadro(r.texto()));
        }
        String encabezado = titulo == null
                ? "<h1 style=\"margin:16px 0 4px;" + MANO + ";font-size:32px;line-height:1.2;color:#2b2b30\">" + escapar(carta.titulo()) + "</h1>"
                : "<img src=\"" + titulo + "\" width=\"" + DibujoCorreo.ANCHO_TITULO + "\" alt=\"" + escapar(carta.titulo())
                + "\" style=\"display:block;margin:14px auto 0;width:100%;max-width:" + DibujoCorreo.ANCHO_TITULO + "px;height:auto;border:0\">";
        return "<!doctype html><html lang=\"es\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<style>@import url('https://fonts.googleapis.com/css2?family=Patrick+Hand&display=swap');@media only screen and (max-width:620px){.px{padding-left:20px!important;padding-right:20px!important}.cifra{width:36px!important;height:48px!important;font-size:25px!important}}</style></head>"
                + "<body style=\"margin:0;padding:0\"><div style=\"display:none;max-height:0;overflow:hidden\">" + escapar(carta.titulo()) + "</div>"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\"><tr><td align=\"center\" style=\"padding:20px 10px\">"
                + "<table role=\"presentation\" width=\"560\" cellpadding=\"0\" cellspacing=\"0\" style=\"width:100%;max-width:560px;border-collapse:separate;border:1px solid #8d8a80;" + HOJA + "\"><tr><td style=\"padding:3px\">"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" bgcolor=\"#f5f1e6\" style=\"border-collapse:separate;background:#f5f1e6;border:2px solid #2b2b30;border-radius:22px 34px 20px 38px/36px 22px 34px 20px\">"
                + "<tr><td class=\"px\" align=\"center\" style=\"padding:30px 40px 0\">"
                + "<img src=\"" + LOGO + "\" width=\"104\" alt=\"Andestral\" style=\"display:block;margin:0 auto;width:104px;height:auto;border:0\">"
                + "<div style=\"margin:4px 0 14px;" + MANO + ";font-size:14px;letter-spacing:4px;color:#6e6c66\">ANDESTRAL</div>"
                + "<span style=\"display:inline-block;padding:4px 18px;border:2px solid " + acento + ";" + TRAZO_A + ";" + MANO + ";font-size:15px;color:" + acento + "\">" + escapar(carta.etiqueta()) + "</span>"
                + encabezado + "</td></tr>"
                + "<tr><td class=\"px\" align=\"center\" style=\"padding:14px 40px 0\">" + cuerpo + "</td></tr>"
                + "<tr><td class=\"px\" style=\"padding:18px 40px 26px\"><table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\"><tr>"
                + "<td align=\"center\" style=\"border-top:2px dashed #a9a391;padding-top:16px;" + MANO + ";font-size:14px;line-height:1.6;color:#6e6c66\">"
                + escapar(carta.nota()) + "<br>Nunca te pediremos tu contraseña por correo.<div style=\"margin-top:10px;color:#2b2b30\">Tu equipo, siempre en la mesa. · © " + Year.now().getValue() + " Andestral</div></td></tr></table></td></tr>"
                + "</table></td></tr></table></td></tr></table></body></html>";
    }

    private static String parrafo(String texto) {
        return "<p style=\"margin:0 0 14px;" + MANO + ";font-size:18px;line-height:1.5;color:#2b2b30\">" + escapar(texto) + "</p>";
    }

    private static String codigo(String cifras) {
        StringBuilder celdas = new StringBuilder("<table role=\"presentation\" cellpadding=\"0\" cellspacing=\"6\" style=\"margin:0 auto 16px;border-collapse:separate\"><tr>");
        for (int i = 0; i < cifras.length(); i++) {
            celdas.append("<td class=\"cifra\" width=\"46\" height=\"58\" align=\"center\" valign=\"middle\" bgcolor=\"#fbf9f2\" style=\"width:46px;height:58px;background:#fbf9f2;border:2px solid #2b2b30;border-right-width:3px;border-bottom-width:3px;")
                    .append(i % 2 == 0 ? "border-radius:14px 9px 16px 8px/10px 16px 8px 14px;" : "border-radius:9px 15px 8px 14px/15px 9px 14px 10px;")
                    .append(MANO).append(";font-size:30px;font-weight:bold;color:#2b2b30\">").append(cifras.charAt(i)).append("</td>");
        }
        return celdas.append("</tr></table>").toString();
    }

    private static String paso(Carta.Paso paso, String acento) {
        return "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin-bottom:14px;border-collapse:separate\"><tr>"
                + "<td width=\"40\" valign=\"top\"><table role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" style=\"border-collapse:separate\"><tr>"
                + "<td width=\"36\" height=\"36\" align=\"center\" valign=\"middle\" style=\"width:36px;height:36px;border:2px solid " + acento + ";" + TRAZO_B + ";" + MANO + ";font-size:19px;color:#2b2b30\">" + escapar(paso.numero()) + "</td></tr></table></td>"
                + "<td align=\"left\" style=\"padding-left:14px;" + MANO + ";font-size:17px;line-height:1.45;color:#6e6c66\"><strong style=\"color:#2b2b30\">" + escapar(paso.titulo()) + "</strong><br>" + escapar(paso.detalle()) + "</td></tr></table>";
    }

    private static String recuadro(String texto) {
        return "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin-bottom:14px;border-collapse:separate\"><tr>"
                + "<td align=\"left\" bgcolor=\"#fbf9f2\" style=\"padding:16px 20px;background:#fbf9f2;border:2px solid #2b2b30;border-radius:20px 12px 22px 10px/12px 22px 10px 20px;" + MANO + ";font-size:16px;line-height:1.55;color:#2b2b30\">"
                + escapar(texto).replace("\n", "<br>") + "</td></tr></table>";
    }
}
