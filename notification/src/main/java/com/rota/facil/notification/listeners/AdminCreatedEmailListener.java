package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.AdminCreatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendAdminCreatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminCreatedEmailListener {
    private final SendAdminCreatedEmailUseCase sendAdminCreatedEmailUseCase;

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_ADMIN_CREATED)
    public void execute(AdminCreatedEvent event) {
        sendAdminCreatedEmailUseCase.execute(event);
    }
}
