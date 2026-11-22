package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.events.internal.TripFinishedEvent;
import com.rota.facil.notification.business.useCases.emails.SendTripFinishedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TripFinishedEmailListener {
    private final SendTripFinishedEmailUseCase sendTripFinishedEmailUseCase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void execute(TripFinishedEvent event) {
        sendTripFinishedEmailUseCase.execute(event);
    }
}
