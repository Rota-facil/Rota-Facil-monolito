package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.events.internal.UserCreatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendAccountCreatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class UserCreatedEmailListener {
    private final SendAccountCreatedEmailUseCase sendAccountCreatedEmailUseCase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void execute(UserCreatedEvent event) {
        sendAccountCreatedEmailUseCase.execute(event);
    }
}
