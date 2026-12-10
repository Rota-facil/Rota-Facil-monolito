package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.DocumentEvaluatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendDocumentEvaluatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DocumentEvaluatedEmailListener {
    private final SendDocumentEvaluatedEmailUseCase sendDocumentEvaluatedEmailUseCase;

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_DOCUMENT_EVALUATED)
    public void execute(DocumentEvaluatedEvent event) {
        sendDocumentEvaluatedEmailUseCase.execute(event);
    }
}
