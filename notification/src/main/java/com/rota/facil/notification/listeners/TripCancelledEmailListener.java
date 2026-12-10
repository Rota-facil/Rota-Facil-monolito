package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.TripCancelledEvent;
import com.rota.facil.notification.business.useCases.emails.SendTripCancelledEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TripCancelledEmailListener {
    private final SendTripCancelledEmailUseCase sendTripCancelledEmailUseCase;

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_TRIP_CANCELLED_EMAIL)
    public void execute(TripCancelledEvent event) {
        sendTripCancelledEmailUseCase.execute(event);
    }
}
