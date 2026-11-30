package com.mallaflex.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String correoRemitente;

    public CorreoService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCodigo(String destinatario, String codigo) {

        SimpleMailMessage mensaje = new SimpleMailMessage();

        mensaje.setFrom(correoRemitente);
        mensaje.setTo(destinatario);
        mensaje.setSubject("Código de verificación - MallaFlex");

        mensaje.setText(
            "Hola,\n\n" +
            "Hemos recibido una solicitud de registro en MallaFlex.\n\n" +
            "Tu código de verificación es: " + codigo + "\n\n" +
            "Este código tiene una vigencia de 5 minutos " +
            "y solamente puede utilizarse una vez.\n\n" +
            "Si no solicitaste este registro, puedes ignorar este mensaje.\n\n" +
            "Saludos,\n" +
            "Equipo MallaFlex"
        );

        try {
            mailSender.send(mensaje);
        } catch (MailException e) {
            log.error("Error técnico al enviar correo SMTP a {}: {}", destinatario, e.getMessage(), e);
            throw new IllegalStateException(
                "No fue posible enviar el correo de verificación.", e
            );
        }
    }
}