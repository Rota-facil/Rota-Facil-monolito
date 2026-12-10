package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.TripCancelledEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class TripCancelledEventSend {
    private final RabbitEventPublisher publisher;

    public TripCancelledEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(TripCancelledEvent event) {
        publisher.publish(RabbitEventType.TRIP_CANCELLED, event);
    }
}
