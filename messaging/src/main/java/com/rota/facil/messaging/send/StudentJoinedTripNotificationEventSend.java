package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.StudentJoinedTripNotificationEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class StudentJoinedTripNotificationEventSend {
    private final RabbitEventPublisher publisher;

    public StudentJoinedTripNotificationEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(StudentJoinedTripNotificationEvent event) {
        publisher.publish(RabbitEventType.STUDENT_JOINED_TRIP_NOTIFICATION, event);
    }
}
