package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.TripFinishedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class TripFinishedEventSend {
    private final RabbitEventPublisher publisher;

    public TripFinishedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(TripFinishedEvent event) {
        publisher.publish(RabbitEventType.TRIP_FINISHED, event);
    }
}
