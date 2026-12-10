package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.AdminCreatedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class AdminCreatedEventSend {
    private final RabbitEventPublisher publisher;

    public AdminCreatedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(AdminCreatedEvent event) {
        publisher.publish(RabbitEventType.ADMIN_CREATED, event);
    }
}
