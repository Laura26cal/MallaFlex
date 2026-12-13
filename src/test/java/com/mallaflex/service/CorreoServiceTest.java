package com.mallaflex.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CorreoServiceTest {

    private JavaMailSender mailSender;
    private CorreoService service;

    @BeforeEach
    void preparar() {
        mailSender = mock(JavaMailSender.class);
        service = new CorreoService(mailSender);
        ReflectionTestUtils.setField(service, "correoRemitente", "noreply@mallaflex.edu.co");
    }

    // Envio de correo

    @Test
    @DisplayName("enviarCodigo construye el SimpleMailMessage con remitente, destinatario y codigo")
    void enviarCodigoExito() {
        service.enviarCodigo("ana@unal.edu.co", "482910");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("noreply@mallaflex.edu.co", msg.getFrom());
        assertArrayEquals(new String[]{"ana@unal.edu.co"}, msg.getTo());
        assertNotNull(msg.getSubject());
        assertTrue(msg.getSubject().endsWith("- MallaFlex"));
        assertNotNull(msg.getText());
        assertTrue(msg.getText().contains("482910"));
    }

    @Test
    @DisplayName("enviarCodigo envuelve MailException en IllegalStateException")
    void enviarCodigoFallaSmtp() {
        doThrow(new MailSendException("Fallo conexion SMTP")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(IllegalStateException.class, () -> service.enviarCodigo("ana@unal.edu.co", "482910"));
    }
}
