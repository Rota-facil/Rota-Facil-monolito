package com.rota.facil.notification.business.helpers.emails;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.context.IContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class EmailSenderTest {
    @Mock private JavaMailSender mailSender;
    @Mock private SpringTemplateEngine templateEngine;
    @InjectMocks private EmailSender sender;
    @Test void shouldIgnoreNullRecipient() {
        sender.execute(null, "Subject", "template", new HashMap<>());
        verifyNoInteractions(mailSender, templateEngine);
    }
    @Test void shouldIgnoreBlankRecipient() {
        sender.execute("  ", "Subject", "template", new HashMap<>());
        verifyNoInteractions(mailSender, templateEngine);
    }
    @Test void shouldSendRenderedEmail() throws Exception {
        ReflectionTestUtils.setField(sender, "from", "sender@example.com");
        var message = new MimeMessage(Session.getInstance(new Properties()));
        var variables = new HashMap<String, Object>();
        variables.put("name", "Ana");
        when(templateEngine.process(eq("email/template"), any(IContext.class))).thenReturn("<p>Hello</p>");
        when(mailSender.createMimeMessage()).thenReturn(message);
        sender.execute("ana@example.com", "Subject", "template", variables);
        verify(mailSender).send(message);
        assertEquals("Subject", message.getSubject());
        assertEquals("ana@example.com", message.getAllRecipients()[0].toString());
        assertEquals("sender@example.com", message.getFrom()[0].toString());
        assertTrue(variables.get("logoDataUri").toString().startsWith("data:image/jpeg;base64,"));
    }
    @Test void shouldPropagateTemplateFailureForRabbitRetry() {
        when(templateEngine.process(eq("email/template"), any(IContext.class))).thenThrow(new IllegalStateException("template failure"));
        assertThrows(IllegalStateException.class, () -> sender.execute("ana@example.com", "Subject", "template", new HashMap<>()));
        verifyNoInteractions(mailSender);
    }
}
