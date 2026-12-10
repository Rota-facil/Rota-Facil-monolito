package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.DocumentEvaluatedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class DocumentEvaluatedEventSend {
    private final RabbitEventPublisher publisher;

    public DocumentEvaluatedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(DocumentEvaluatedEvent event) {
        publisher.publish(RabbitEventType.DOCUMENT_EVALUATED, event);
    }
}
