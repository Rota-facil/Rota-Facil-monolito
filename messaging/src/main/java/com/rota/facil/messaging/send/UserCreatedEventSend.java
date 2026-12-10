package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.UserCreatedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class UserCreatedEventSend {
    private final RabbitEventPublisher publisher;

    public UserCreatedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(UserCreatedEvent event) {
        publisher.publish(RabbitEventType.USER_CREATED, event);
    }
}
