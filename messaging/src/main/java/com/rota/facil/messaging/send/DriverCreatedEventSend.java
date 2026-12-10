package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.DriverCreatedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class DriverCreatedEventSend {
    private final RabbitEventPublisher publisher;

    public DriverCreatedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(DriverCreatedEvent event) {
        publisher.publish(RabbitEventType.DRIVER_CREATED, event);
    }
}
