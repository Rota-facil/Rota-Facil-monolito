package com.rota.facil.notification.listeners;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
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

@Component
@RequiredArgsConstructor
public class TripNotificationListener {
    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_TRIP_STARTED)
    public void onTripStarted(TripStartedNotificationEvent event) {
        notificationService.registerTripStarted(event);
    }

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_TRIP_CANCELLED)
    public void onTripCancelled(TripCancelledNotificationEvent event) {
        notificationService.registerTripCancelled(event);
    }

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_TRIP_FINISHED)
    public void onTripFinished(TripFinishedNotificationEvent event) {
        notificationService.registerTripFinished(event);
    }

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_STUDENT_JOINED_TRIP)
    public void onStudentJoined(StudentJoinedTripNotificationEvent event) {
        notificationService.registerStudentJoined(event);
    }

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_STUDENT_LEFT_TRIP)
    public void onStudentLeft(StudentLeftTripNotificationEvent event) {
        notificationService.registerStudentLeft(event);
    }

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_BOARD_POINT_ARRIVAL)
    public void onBoardPointArrival(BoardPointArrivalNotificationEvent event) {
        notificationService.registerBoardPointArrival(event);
    }

    @RabbitListener(queues = RabbitQueues.NOTIFICATION_INSTITUTION_ARRIVAL)
    public void onInstitutionArrival(InstitutionArrivalNotificationEvent event) {
        notificationService.registerInstitutionArrival(event);
    }
}
