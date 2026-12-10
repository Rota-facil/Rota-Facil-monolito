package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.PrefectureApplicationEvaluatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendPrefectureApplicationEvaluatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PrefectureApplicationEvaluatedEmailListener {
    private final SendPrefectureApplicationEvaluatedEmailUseCase sendPrefectureApplicationEvaluatedEmailUseCase;

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_PREFECTURE_APPLICATION_EVALUATED)
    public void execute(PrefectureApplicationEvaluatedEvent event) {
        sendPrefectureApplicationEvaluatedEmailUseCase.execute(event);
    }
}
