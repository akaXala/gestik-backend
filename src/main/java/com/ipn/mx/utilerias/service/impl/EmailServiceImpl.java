package com.ipn.mx.utilerias.service.impl;

import com.ipn.mx.utilerias.CorreoUtil;
import com.ipn.mx.utilerias.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    private static final String NOMBRE_REMITENTE = "GESTIK";

    private final JavaMailSender mailSender;
    private final String remitente;

    public EmailServiceImpl(JavaMailSender mailSender, @Value("${app.mail.remitente}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    @Override
    public void enviarHtml(String destinatario, String asunto, String cuerpoHtml) {
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, StandardCharsets.UTF_8.name());
            helper.setFrom(remitente, NOMBRE_REMITENTE);
            helper.setTo(destinatario);
            helper.setSubject(asunto);
            helper.setText(cuerpoHtml, true);
            mailSender.send(mensaje);
            log.info("Correo enviado a {}", CorreoUtil.enmascarar(destinatario));
        } catch (MailException | MessagingException | UnsupportedEncodingException e) {
            // Solo la primera línea del mensaje: nunca la traza ni datos de la conexión
            log.warn("No se pudo enviar el correo a {}: {}", CorreoUtil.enmascarar(destinatario), primeraLinea(e));
        }
    }

    private static String primeraLinea(Exception e) {
        String mensaje = e.getMessage();
        return mensaje == null ? e.getClass().getSimpleName() : mensaje.lines().findFirst().orElse("");
    }
}
