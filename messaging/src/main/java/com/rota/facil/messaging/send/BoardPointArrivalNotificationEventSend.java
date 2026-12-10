package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.BoardPointArrivalNotificationEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class BoardPointArrivalNotificationEventSend {
    private final RabbitEventPublisher publisher;

    public BoardPointArrivalNotificationEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(BoardPointArrivalNotificationEvent event) {
        publisher.publish(RabbitEventType.BOARD_POINT_ARRIVAL_NOTIFICATION, event);
    }
}
