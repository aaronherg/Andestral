package com.gooservis.andestral.Componentes.Correo;

import jakarta.annotation.PreDestroy;
import jakarta.mail.internet.MimeMessage;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.util.HtmlUtils;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class CorreoService {
    private static final Logger LOG = LoggerFactory.getLogger(CorreoService.class);
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ExecutorService envios = Executors.newSingleThreadExecutor();
    private final ObjectProvider<JavaMailSender> emisor;
    private final String host;
    private final String puerto;
    private final String usuario;
    private final String contrasena;
    private final String remitente;
    private final String servicioUrl;
    private final String servicioClave;

    public CorreoService(ObjectProvider<JavaMailSender> emisor,
                         @Value("${spring.mail.host:}") String host,
                         @Value("${spring.mail.port:587}") String puerto,
                         @Value("${spring.mail.username:}") String usuario,
                         @Value("${spring.mail.password:}") String contrasena,
                         @Value("${app.correo.remitente:}") String remitente,
                         @Value("${app.emailsend.url:}") String servicioUrl,
                         @Value("${app.emailsend.apikey:}") String servicioClave) {
        this.emisor = emisor;
        this.host = host.strip();
        this.puerto = puerto.strip();
        this.usuario = usuario.strip();
        this.contrasena = "smtp.gmail.com".equalsIgnoreCase(host.strip()) ? contrasena.replaceAll("\\s+", "") : contrasena;
        this.remitente = remitente.isBlank() ? usuario.strip() : remitente.strip();
        this.servicioUrl = servicioUrl.strip();
        this.servicioClave = servicioClave.strip();
    }

    @PreDestroy
    public void detener() {
        envios.shutdown();
    }

    public void enviarCodigo(String destino, String asunto, String codigo) {
        if (!configurado()) {
            LOG.warn("SMTP sin configurar. Código de {} para {}: {}", asunto, destino, codigo);
            return;
        }
        try {
            enviar(destino, "Andestral · " + asunto, PlantillaCorreo.codigo(asunto, codigo));
        } catch (Exception error) {
            throw new IllegalStateException("No fue posible enviar el correo con el código", error);
        }
    }

    public void avisar(String destino, String asunto, Carta carta) {
        if (!configurado()) return;
        envios.execute(() -> {
            try {
                enviar(destino, "Andestral · " + asunto, carta);
            } catch (Exception error) {
                LOG.warn("No se envió el aviso \"{}\": {}", asunto, error.getMessage());
            }
        });
    }

    private boolean configurado() {
        return !host.isEmpty() && !usuario.isEmpty() && !contrasena.isEmpty();
    }

    private void enviar(String destino, String asunto, Carta carta) throws Exception {
        String texto = HtmlUtils.htmlEscape(carta.enTexto(), "UTF-8");
        try {
            JavaMailSender mail = emisor.getIfAvailable();
            if (mail == null) throw new IllegalStateException("No hay servidor de correo");
            MimeMessage mensaje = mail.createMimeMessage();
            MimeMessageHelper ayuda = new MimeMessageHelper(mensaje, true, "UTF-8");
            ayuda.setFrom(remitente, "Andestral");
            ayuda.setTo(destino);
            ayuda.setSubject(asunto);
            ayuda.setText(carta.enTexto(), "<body style=\"margin:0\"><div style=\"display:none;max-height:0;overflow:hidden\">" + texto
                    + "</div><div style=\"text-align:center;padding:12px 0\"><img src=\"cid:carta\" width=\"600\" alt=\"" + texto
                    + "\" style=\"width:100%;max-width:600px;height:auto;border:0\"></div></body>");
            ayuda.addInline("carta", new ByteArrayResource(DibujoCorreo.dibujar(carta)), "image/png");
            mail.send(mensaje);
        } catch (Exception error) {
            if (servicioUrl.isEmpty() || servicioClave.isEmpty()) throw error;
            LOG.warn("El envío directo falló ({}); se usa el servicio de correo sin dibujo.", error.getClass().getSimpleName());
            porServicio(destino, asunto, "<div style=\"font:16px/1.7 sans-serif;color:#2b2b30;background:#f5f1e6;border:2px solid #2b2b30;border-radius:22px;max-width:520px;margin:12px auto;padding:28px\">" + texto + "</div>");
        }
    }

    private void porServicio(String destino, String asunto, String html) throws Exception {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("apikey", servicioClave);
        cuerpo.put("permiso", "enviar_correo");
        cuerpo.put("metodo", "enviarCorreo");
        cuerpo.put("smtpHost", host);
        cuerpo.put("smtpUsername", usuario);
        cuerpo.put("smtpPassword", contrasena);
        cuerpo.put("smtpPort", puerto);
        cuerpo.put("smtpSecure", "465".equals(puerto) ? "ssl" : "tls");
        cuerpo.put("destinatario", destino);
        cuerpo.put("asunto", asunto);
        cuerpo.put("html", html);
        cuerpo.put("correoRemitente", remitente);
        cuerpo.put("nombreRemitente", "Andestral");
        HttpRequest solicitud = HttpRequest.newBuilder(URI.create(servicioUrl)).timeout(Duration.ofSeconds(35))
                .header("Content-Type", "application/json; charset=utf-8").header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(cuerpo), StandardCharsets.UTF_8)).build();
        HttpResponse<String> respuesta = http.send(solicitud, HttpResponse.BodyHandlers.ofString());
        if (respuesta.statusCode() >= 300 || !"Success".equals(JSON.readTree(respuesta.body()).path("validation").asString(""))) {
            throw new IllegalStateException("El servicio de correo respondió " + respuesta.statusCode());
        }
    }
}
