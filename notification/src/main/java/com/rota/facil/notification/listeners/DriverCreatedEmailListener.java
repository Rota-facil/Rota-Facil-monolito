package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.DriverCreatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendDriverCreatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DriverCreatedEmailListener {
    private final SendDriverCreatedEmailUseCase sendDriverCreatedEmailUseCase;

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_DRIVER_CREATED)
    public void execute(DriverCreatedEvent event) {
        sendDriverCreatedEmailUseCase.execute(event);
    }
}
