package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class CreateDefaultAdminUserEventSend {
    private final RabbitEventPublisher publisher;

    public CreateDefaultAdminUserEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(CreateDefaultAdminUserEvent event) {
        publisher.publish(RabbitEventType.CREATE_DEFAULT_ADMIN_USER, event);
    }
}
