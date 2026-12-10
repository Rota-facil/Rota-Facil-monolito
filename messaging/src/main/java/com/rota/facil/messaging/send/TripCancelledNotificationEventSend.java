package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.TripCancelledNotificationEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class TripCancelledNotificationEventSend {
    private final RabbitEventPublisher publisher;

    public TripCancelledNotificationEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(TripCancelledNotificationEvent event) {
        publisher.publish(RabbitEventType.TRIP_CANCELLED_NOTIFICATION, event);
    }
}
