package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.TripStartedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class TripStartedEventSend {
    private final RabbitEventPublisher publisher;

    public TripStartedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(TripStartedEvent event) {
        publisher.publish(RabbitEventType.TRIP_STARTED, event);
    }
}
