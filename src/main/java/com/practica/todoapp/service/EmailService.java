package com.practica.todoapp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    @Value("${app.url}")
    private String appUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarEmailRecuperacion(String emailDestino, String token)
            throws MessagingException {

        String enlace = appUrl + "/reset-password.html?token=" + token;

        String cuerpo = """
                <div style="font-family: monospace; max-width: 480px; margin: 0 auto;">
                    <h2 style="color: #c8f03c;">todo.app — Recuperar contraseña</h2>
                    <p>Has solicitado restablecer tu contraseña.</p>
                    <p>Haz clic en el siguiente enlace. Expira en <strong>1 hora</strong>.</p>
                    <a href="%s"
                       style="display:inline-block; margin-top:12px; padding:10px 20px;
                              background:#c8f03c; color:#000; text-decoration:none;
                              border-radius:2px; font-weight:bold;">
                        Restablecer contraseña
                    </a>
                    <p style="margin-top:24px; color:#888; font-size:0.8rem;">
                        Si no solicitaste esto, ignora este email.
                    </p>
                </div>
                """.formatted(enlace);

        MimeMessage mensaje = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

        helper.setFrom(remitente);
        helper.setTo(emailDestino);
        helper.setSubject("todo.app — Recupera tu contraseña");
        helper.setText(cuerpo, true); // true = HTML

        mailSender.send(mensaje);
    }
}