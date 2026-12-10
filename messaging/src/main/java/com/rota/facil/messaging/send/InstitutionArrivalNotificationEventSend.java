package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.InstitutionArrivalNotificationEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class InstitutionArrivalNotificationEventSend {
    private final RabbitEventPublisher publisher;

    public InstitutionArrivalNotificationEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(InstitutionArrivalNotificationEvent event) {
        publisher.publish(RabbitEventType.INSTITUTION_ARRIVAL_NOTIFICATION, event);
    }
}
