package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.events.internal.PrefectureApplicationEvaluatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendPrefectureApplicationEvaluatedEmailUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class PrefectureApplicationEvaluatedEmailListener {
    private final SendPrefectureApplicationEvaluatedEmailUseCase sendPrefectureApplicationEvaluatedEmailUseCase;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void execute(PrefectureApplicationEvaluatedEvent event) {
        sendPrefectureApplicationEvaluatedEmailUseCase.execute(event);
    }
}
