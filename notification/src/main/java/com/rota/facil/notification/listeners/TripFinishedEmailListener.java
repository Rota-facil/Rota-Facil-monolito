package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.TripFinishedEvent;
import com.rota.facil.notification.business.useCases.emails.SendTripFinishedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TripFinishedEmailListener {
    private final SendTripFinishedEmailUseCase sendTripFinishedEmailUseCase;

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_TRIP_FINISHED_EMAIL)
    public void execute(TripFinishedEvent event) {
        sendTripFinishedEmailUseCase.execute(event);
    }
}
