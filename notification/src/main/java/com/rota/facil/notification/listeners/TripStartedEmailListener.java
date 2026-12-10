package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.TripStartedEvent;
import com.rota.facil.notification.business.useCases.emails.SendTripStartedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TripStartedEmailListener {
    private final SendTripStartedEmailUseCase sendTripStartedEmailUseCase;

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_TRIP_STARTED_EMAIL)
    public void execute(TripStartedEvent event) {
        sendTripStartedEmailUseCase.execute(event);
    }
}
