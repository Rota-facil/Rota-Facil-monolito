package com.rota.facil.notification.business.helpers.emails;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.IOException;
import java.util.Base64;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailSender {
    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Value("${app.mail.from:no-reply@rotafacil.com.br}")
    private String from;

    @Async("emailTaskExecutor")
    public void execute(String recipient, String subject, String template, Map<String, Object> variables) {
        if (recipient == null || recipient.isBlank()) return;

        try {
            variables.put("logoDataUri", logoDataUri());

            Context context = new Context();
            context.setVariables(variables);
            String html = templateEngine.process("email/" + template, context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException | IOException | RuntimeException exception) {
            log.error("Could not send Rota Fácil email to {} using template {}", recipient, template, exception);
        }
    }

    private String logoDataUri() throws IOException {
        ClassPathResource logo = new ClassPathResource("static/logo/rota-facil.jpeg");
        return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(logo.getContentAsByteArray());
    }
}
