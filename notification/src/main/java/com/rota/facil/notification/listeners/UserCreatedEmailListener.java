package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.UserCreatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendAccountCreatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserCreatedEmailListener {
    private final SendAccountCreatedEmailUseCase sendAccountCreatedEmailUseCase;

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_USER_CREATED)
    public void execute(UserCreatedEvent event) {
        sendAccountCreatedEmailUseCase.execute(event);
    }
}
