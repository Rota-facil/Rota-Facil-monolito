package com.rota.facil.messaging.config;

import com.rota.facil.messaging.events.internal.*;

public enum RabbitEventType {
    AUDIT_EVENT_REQUESTED("audit.event.requested", AuditEventRequestedEvent.class),
    BOARD_POINT_ARRIVAL_NOTIFICATION("trip.board-point.arrival.notification", BoardPointArrivalNotificationEvent.class),
    CREATE_DEFAULT_ADMIN_USER("prefecture.admin.creation.requested", CreateDefaultAdminUserEvent.class),
    ADMIN_CREATED("prefecture.admin.created", AdminCreatedEvent.class),
    DOCUMENT_EVALUATED("document.evaluated", DocumentEvaluatedEvent.class),
    DRIVER_CREATED("user.driver.created", DriverCreatedEvent.class),
    INSTITUTION_ARRIVAL_NOTIFICATION("trip.institution.arrival.notification", InstitutionArrivalNotificationEvent.class),
    PREFECTURE_APPLICATION_EVALUATED("prefecture.application.evaluated", PrefectureApplicationEvaluatedEvent.class),
    PREFECTURE_DEACTIVATED("prefecture.deactivated", PrefectureDeactivatedEvent.class),
    STUDENT_JOINED_TRIP_NOTIFICATION("trip.student.joined.notification", StudentJoinedTripNotificationEvent.class),
    STUDENT_LEFT_TRIP_NOTIFICATION("trip.student.left.notification", StudentLeftTripNotificationEvent.class),
    TRIP_CANCELLED("trip.cancelled", TripCancelledEvent.class),
    TRIP_CANCELLED_NOTIFICATION("trip.cancelled.notification", TripCancelledNotificationEvent.class),
    TRIP_FINISHED("trip.finished", TripFinishedEvent.class),
    TRIP_FINISHED_NOTIFICATION("trip.finished.notification", TripFinishedNotificationEvent.class),
    TRIP_STARTED("trip.started", TripStartedEvent.class),
    TRIP_STARTED_NOTIFICATION("trip.started.notification", TripStartedNotificationEvent.class),
    USER_ACCOUNT_STATUS_CHANGED("user.account.status.changed", UserAccountStatusChangedEvent.class),
    USER_CREATED("user.created", UserCreatedEvent.class),
    VEHICLE_DELETED("vehicle.deleted", VehicleDeletedEvent.class);

    private final String routingKey;
    private final Class<?> payloadType;

    RabbitEventType(String routingKey, Class<?> payloadType) {
        this.routingKey = routingKey;
        this.payloadType = payloadType;
    }

    public String routingKey() {
        return routingKey;
    }

    public Class<?> payloadType() {
        return payloadType;
    }
}
