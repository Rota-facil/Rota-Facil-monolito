package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.events.internal.TripCancelledEvent;
import com.rota.facil.notification.business.useCases.emails.SendTripCancelledEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TripCancelledEmailListener {
    private final SendTripCancelledEmailUseCase sendTripCancelledEmailUseCase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void execute(TripCancelledEvent event) {
        sendTripCancelledEmailUseCase.execute(event);
    }
}
