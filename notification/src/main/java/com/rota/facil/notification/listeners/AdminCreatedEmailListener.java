package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import com.rota.facil.notification.business.useCases.emails.SendAdminCreatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class AdminCreatedEmailListener {
    private final SendAdminCreatedEmailUseCase sendAdminCreatedEmailUseCase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void execute(CreateDefaultAdminUserEvent event) {
        sendAdminCreatedEmailUseCase.execute(event);
    }
}
