package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.TripStartedNotificationEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class TripStartedNotificationEventSend {
    private final RabbitEventPublisher publisher;

    public TripStartedNotificationEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(TripStartedNotificationEvent event) {
        publisher.publish(RabbitEventType.TRIP_STARTED_NOTIFICATION, event);
    }
}
