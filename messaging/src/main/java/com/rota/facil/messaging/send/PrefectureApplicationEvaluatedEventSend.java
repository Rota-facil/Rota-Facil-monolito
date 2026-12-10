package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.PrefectureApplicationEvaluatedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class PrefectureApplicationEvaluatedEventSend {
    private final RabbitEventPublisher publisher;

    public PrefectureApplicationEvaluatedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(PrefectureApplicationEvaluatedEvent event) {
        publisher.publish(RabbitEventType.PREFECTURE_APPLICATION_EVALUATED, event);
    }
}
