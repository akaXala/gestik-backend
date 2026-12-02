package com.ipn.mx.utilerias.service.impl;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmailServiceImplTest {

    private JavaMailSender mailSender;
    private EmailServiceImpl servicio;

    @BeforeEach
    void preparar() {
        mailSender = mock(JavaMailSender.class);
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));
        servicio = new EmailServiceImpl(mailSender, "gestik@example.com");
    }

    @Test
    void armaYEnviaElCorreoHtml() throws Exception {
        servicio.enviarHtml("alumno@example.com", "Asunto", "<p>Hola</p>");

        org.mockito.ArgumentCaptor<MimeMessage> captor = org.mockito.ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(captor.capture());
        assertEquals("Asunto", captor.getValue().getSubject());
        assertEquals("alumno@example.com", captor.getValue().getAllRecipients()[0].toString());
    }

    @Test
    void siFallaElSmtpNoLanzaNada() {
        doThrow(new MailSendException("Mail server connection failed")).when(mailSender).send(any(MimeMessage.class));

        assertDoesNotThrow(() -> servicio.enviarHtml("alumno@example.com", "Asunto", "<p>Hola</p>"));
    }
}
