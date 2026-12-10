package com.rota.facil.messaging.config;

import com.rota.facil.messaging.events.internal.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConverter;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RabbitMessageConverterTest {
    private final MessageConverter converter = new RabbitConfig().rabbitMessageConverter();

    @ParameterizedTest
    @EnumSource(RabbitEventType.class)
    void roundTripsEveryEventContractWithItsDeclaredJavaTypes(RabbitEventType type) throws Exception {
        var components = type.payloadType().getRecordComponents();
        var classes = Arrays.stream(components).map(java.lang.reflect.RecordComponent::getType).toArray(Class<?>[]::new);
        Object[] values = Arrays.stream(classes).map(c -> {
            if (c == UUID.class) return UUID.randomUUID();
            if (c == List.class) return List.of();
            if (c == Map.class) return Map.of("active", false);
            if (c == boolean.class) return true;
            if (c == NotificationRecipient.class) return new NotificationRecipient(UUID.randomUUID(), "Aluno");
            if (c == EmailRecipient.class) return new EmailRecipient("Aluno", "aluno@example.test");
            return "valor de teste";
        }).toArray();
        Object event = type.payloadType().getDeclaredConstructor(classes).newInstance(values);
        var properties = properties();

        Message message = converter.toMessage(event, properties);

        assertEquals(event, converter.fromMessage(message));
        assertEquals(type.payloadType().getName(), properties.getHeader("__TypeId__"));
    }

    @Test
    void preservesCredentialEventWithoutKeyAndKeepsItsStringRepresentationRedacted() {
        var event = admin();
        Message message = converter.toMessage(event, properties());
        assertEquals(MessageProperties.CONTENT_TYPE_JSON, message.getMessageProperties().getContentType());
        assertEquals(event, converter.fromMessage(message));
        assertFalse(event.toString().contains(event.password()));
    }

    private MessageProperties properties() {
        var properties = new MessageProperties();
        properties.setMessageId(UUID.randomUUID().toString());
        return properties;
    }

    private CreateDefaultAdminUserEvent admin() {
        return new CreateDefaultAdminUserEvent(UUID.randomUUID(), "Cidade", "Admin", "admin@example.test", "123", "senha-ficticia");
    }
}
