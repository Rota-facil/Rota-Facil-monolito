package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class AuditEventRequestedEventSend {
    private final RabbitEventPublisher publisher;

    public AuditEventRequestedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(AuditEventRequestedEvent event) {
        publisher.publish(RabbitEventType.AUDIT_EVENT_REQUESTED, event);
    }
}
