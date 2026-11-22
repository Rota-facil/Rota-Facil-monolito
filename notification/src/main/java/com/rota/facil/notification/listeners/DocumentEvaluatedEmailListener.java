package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.events.internal.DocumentEvaluatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendDocumentEvaluatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class DocumentEvaluatedEmailListener {
    private final SendDocumentEvaluatedEmailUseCase sendDocumentEvaluatedEmailUseCase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void execute(DocumentEvaluatedEvent event) {
        sendDocumentEvaluatedEmailUseCase.execute(event);
    }
}
