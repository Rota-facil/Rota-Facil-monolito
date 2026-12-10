package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.StudentLeftTripNotificationEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class StudentLeftTripNotificationEventSend {
    private final RabbitEventPublisher publisher;

    public StudentLeftTripNotificationEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(StudentLeftTripNotificationEvent event) {
        publisher.publish(RabbitEventType.STUDENT_LEFT_TRIP_NOTIFICATION, event);
    }
}
