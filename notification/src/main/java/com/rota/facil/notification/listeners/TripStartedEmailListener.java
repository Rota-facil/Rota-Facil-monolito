package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.events.internal.TripStartedEvent;
import com.rota.facil.notification.business.useCases.emails.SendTripStartedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TripStartedEmailListener {
    private final SendTripStartedEmailUseCase sendTripStartedEmailUseCase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void execute(TripStartedEvent event) {
        sendTripStartedEmailUseCase.execute(event);
    }
}
