package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class PrefectureDeactivatedEventSend {
    private final RabbitEventPublisher publisher;

    public PrefectureDeactivatedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(PrefectureDeactivatedEvent event) {
        publisher.publish(RabbitEventType.PREFECTURE_DEACTIVATED, event);
    }
}
