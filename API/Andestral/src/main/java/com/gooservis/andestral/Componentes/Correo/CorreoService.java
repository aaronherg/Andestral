package com.gooservis.andestral.Componentes.Correo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class CorreoService {
    private static final Logger LOG = LoggerFactory.getLogger(CorreoService.class);
    private final ObjectProvider<JavaMailSender> emisor;
    private final String host;
    private final String remitente;

    public CorreoService(ObjectProvider<JavaMailSender> emisor, @Value("${spring.mail.host:}") String host, @Value("${app.correo.remitente:}") String remitente) {
        this.emisor = emisor;
        this.host = host;
        this.remitente = remitente;
    }

    public void enviarCodigo(String destino, String asunto, String codigo) {
        JavaMailSender mail = emisor.getIfAvailable();
        if (mail == null || host.isBlank()) {
            LOG.warn("SMTP sin configurar. Código de {} para {}: {}", asunto, destino, codigo);
            return;
        }
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destino);
        mensaje.setSubject("Andestral · " + asunto);
        mensaje.setText("Tu código es " + codigo + ". Vence en 10 minutos. Si no lo pediste, ignora este correo.");
        try {
            mail.send(mensaje);
        } catch (Exception error) {
            throw new IllegalStateException("No fue posible enviar el correo con el código", error);
        }
    }
}
