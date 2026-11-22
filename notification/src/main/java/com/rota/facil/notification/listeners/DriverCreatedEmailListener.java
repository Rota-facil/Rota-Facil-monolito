package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.events.internal.DriverCreatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendDriverCreatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class DriverCreatedEmailListener {
    private final SendDriverCreatedEmailUseCase sendDriverCreatedEmailUseCase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void execute(DriverCreatedEvent event) {
        sendDriverCreatedEmailUseCase.execute(event);
    }
}
