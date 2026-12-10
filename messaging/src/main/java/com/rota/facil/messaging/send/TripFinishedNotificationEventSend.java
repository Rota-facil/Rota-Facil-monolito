package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.TripFinishedNotificationEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class TripFinishedNotificationEventSend {
    private final RabbitEventPublisher publisher;

    public TripFinishedNotificationEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(TripFinishedNotificationEvent event) {
        publisher.publish(RabbitEventType.TRIP_FINISHED_NOTIFICATION, event);
    }
}
