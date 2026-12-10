package com.rota.facil.messaging.config;

import java.util.List;

public final class RabbitQueues {
    public static final String EVENTS_EXCHANGE = "rota-facil.events";
    public static final String DEAD_LETTER_EXCHANGE = "rota-facil.events.dlx";
    public static final String AUDIT_EVENT_REQUESTED = "audit.event.requested";
    public static final String AUDIT_USER_ACCOUNT_STATUS_CHANGED = "audit.user.account.status.changed";
    public static final String SECURITY_CREATE_DEFAULT_ADMIN = "security.admin.creation";
    public static final String NOTIFICATION_ADMIN_CREATED = "notification.admin.created";
    public static final String NOTIFICATION_USER_CREATED = "notification.user.created";
    public static final String NOTIFICATION_DRIVER_CREATED = "notification.driver.created";
    public static final String NOTIFICATION_DOCUMENT_EVALUATED = "notification.document.evaluated";
    public static final String NOTIFICATION_PREFECTURE_APPLICATION_EVALUATED = "notification.prefecture.application.evaluated";
    public static final String NOTIFICATION_TRIP_STARTED_EMAIL = "notification.trip.started.email";
    public static final String NOTIFICATION_TRIP_CANCELLED_EMAIL = "notification.trip.cancelled.email";
    public static final String NOTIFICATION_TRIP_FINISHED_EMAIL = "notification.trip.finished.email";
    public static final String USERS_PREFECTURE_DEACTIVATED = "users.prefecture.deactivated";
    public static final String PLACES_PREFECTURE_DEACTIVATED = "places.prefecture.deactivated";
    public static final String VEHICLES_PREFECTURE_DEACTIVATED = "vehicles.prefecture.deactivated";
    public static final String JOURNEY_PREFECTURE_DEACTIVATED = "journey.prefecture.deactivated";
    public static final String JOURNEY_VEHICLE_DELETED = "journey.vehicle.deleted";
    public static final String NOTIFICATION_TRIP_STARTED = "notification.trip.started";
    public static final String NOTIFICATION_TRIP_CANCELLED = "notification.trip.cancelled";
    public static final String NOTIFICATION_TRIP_FINISHED = "notification.trip.finished";
    public static final String NOTIFICATION_STUDENT_JOINED_TRIP = "notification.student.joined.trip";
    public static final String NOTIFICATION_STUDENT_LEFT_TRIP = "notification.student.left.trip";
    public static final String NOTIFICATION_BOARD_POINT_ARRIVAL = "notification.board.point.arrival";
    public static final String NOTIFICATION_INSTITUTION_ARRIVAL = "notification.institution.arrival";

    private RabbitQueues() {
    }

    public static List<Subscription> subscriptions() {
        return List.of(
                new Subscription(AUDIT_EVENT_REQUESTED, RabbitEventType.AUDIT_EVENT_REQUESTED),
                new Subscription(AUDIT_USER_ACCOUNT_STATUS_CHANGED, RabbitEventType.USER_ACCOUNT_STATUS_CHANGED),
                new Subscription(SECURITY_CREATE_DEFAULT_ADMIN, RabbitEventType.CREATE_DEFAULT_ADMIN_USER),
                new Subscription(NOTIFICATION_ADMIN_CREATED, RabbitEventType.ADMIN_CREATED),
                new Subscription(NOTIFICATION_USER_CREATED, RabbitEventType.USER_CREATED),
                new Subscription(NOTIFICATION_DRIVER_CREATED, RabbitEventType.DRIVER_CREATED),
                new Subscription(NOTIFICATION_DOCUMENT_EVALUATED, RabbitEventType.DOCUMENT_EVALUATED),
                new Subscription(NOTIFICATION_PREFECTURE_APPLICATION_EVALUATED, RabbitEventType.PREFECTURE_APPLICATION_EVALUATED),
                new Subscription(NOTIFICATION_TRIP_STARTED_EMAIL, RabbitEventType.TRIP_STARTED),
                new Subscription(NOTIFICATION_TRIP_CANCELLED_EMAIL, RabbitEventType.TRIP_CANCELLED),
                new Subscription(NOTIFICATION_TRIP_FINISHED_EMAIL, RabbitEventType.TRIP_FINISHED),
                new Subscription(USERS_PREFECTURE_DEACTIVATED, RabbitEventType.PREFECTURE_DEACTIVATED),
                new Subscription(PLACES_PREFECTURE_DEACTIVATED, RabbitEventType.PREFECTURE_DEACTIVATED),
                new Subscription(VEHICLES_PREFECTURE_DEACTIVATED, RabbitEventType.PREFECTURE_DEACTIVATED),
                new Subscription(JOURNEY_PREFECTURE_DEACTIVATED, RabbitEventType.PREFECTURE_DEACTIVATED),
                new Subscription(JOURNEY_VEHICLE_DELETED, RabbitEventType.VEHICLE_DELETED),
                new Subscription(NOTIFICATION_TRIP_STARTED, RabbitEventType.TRIP_STARTED_NOTIFICATION),
                new Subscription(NOTIFICATION_TRIP_CANCELLED, RabbitEventType.TRIP_CANCELLED_NOTIFICATION),
                new Subscription(NOTIFICATION_TRIP_FINISHED, RabbitEventType.TRIP_FINISHED_NOTIFICATION),
                new Subscription(NOTIFICATION_STUDENT_JOINED_TRIP, RabbitEventType.STUDENT_JOINED_TRIP_NOTIFICATION),
                new Subscription(NOTIFICATION_STUDENT_LEFT_TRIP, RabbitEventType.STUDENT_LEFT_TRIP_NOTIFICATION),
                new Subscription(NOTIFICATION_BOARD_POINT_ARRIVAL, RabbitEventType.BOARD_POINT_ARRIVAL_NOTIFICATION),
                new Subscription(NOTIFICATION_INSTITUTION_ARRIVAL, RabbitEventType.INSTITUTION_ARRIVAL_NOTIFICATION)
        );
    }

    public record Subscription(String queue, RabbitEventType eventType) {
        public String deadLetterQueue() {
            return queue + ".dlq";
        }
    }
}
