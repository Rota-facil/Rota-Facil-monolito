package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.events.internal.BoardPointArrivalNotificationEvent;
import com.rota.facil.messaging.events.internal.InstitutionArrivalNotificationEvent;
import com.rota.facil.messaging.events.internal.StudentJoinedTripNotificationEvent;
import com.rota.facil.messaging.events.internal.StudentLeftTripNotificationEvent;
import com.rota.facil.messaging.events.internal.TripCancelledNotificationEvent;
import com.rota.facil.messaging.events.internal.TripFinishedNotificationEvent;
import com.rota.facil.messaging.events.internal.TripStartedNotificationEvent;
import com.rota.facil.notification.business.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TripNotificationListener {
    private final NotificationService notificationService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTripStarted(TripStartedNotificationEvent event) {
        notificationService.registerTripStarted(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTripCancelled(TripCancelledNotificationEvent event) {
        notificationService.registerTripCancelled(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTripFinished(TripFinishedNotificationEvent event) {
        notificationService.registerTripFinished(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStudentJoined(StudentJoinedTripNotificationEvent event) {
        notificationService.registerStudentJoined(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStudentLeft(StudentLeftTripNotificationEvent event) {
        notificationService.registerStudentLeft(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBoardPointArrival(BoardPointArrivalNotificationEvent event) {
        notificationService.registerBoardPointArrival(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onInstitutionArrival(InstitutionArrivalNotificationEvent event) {
        notificationService.registerInstitutionArrival(event);
    }
}
