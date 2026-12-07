package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.messaging.events.internal.EmailRecipient;
import com.rota.facil.messaging.events.internal.NotificationRecipient;
import com.rota.facil.messaging.events.internal.BoardPointArrivalNotificationEvent;
import com.rota.facil.messaging.events.internal.InstitutionArrivalNotificationEvent;
import com.rota.facil.messaging.events.internal.TripCancelledEvent;
import com.rota.facil.messaging.events.internal.TripCancelledNotificationEvent;
import com.rota.facil.messaging.events.internal.TripFinishedEvent;
import com.rota.facil.messaging.events.internal.TripFinishedNotificationEvent;
import com.rota.facil.messaging.events.internal.TripStartedEvent;
import com.rota.facil.messaging.events.internal.TripStartedNotificationEvent;
import com.rota.facil.messaging.events.internal.StudentJoinedTripNotificationEvent;
import com.rota.facil.messaging.events.internal.StudentLeftTripNotificationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TripNotificationEventFactory {
    private final TripUserRepository tripUserRepository;

    public TripStartedEvent started(TripEntity trip) {
        return new TripStartedEvent(trip.getId(), trip.getName(), students(trip), driver(trip));
    }

    public TripCancelledEvent cancelled(TripEntity trip) {
        return new TripCancelledEvent(
                trip.getId(),
                trip.getName(),
                trip.getReasonOfCancellation(),
                students(trip),
                driver(trip)
        );
    }

    public TripFinishedEvent finished(TripEntity trip) {
        return new TripFinishedEvent(trip.getId(), trip.getName(), students(trip), driver(trip));
    }

    public TripStartedNotificationEvent startedNotification(TripEntity trip) {
        return new TripStartedNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                notificationDriver(trip), notificationStudents(trip));
    }

    public TripCancelledNotificationEvent cancelledNotification(TripEntity trip) {
        return new TripCancelledNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                trip.getReasonOfCancellation(), notificationDriver(trip), notificationStudents(trip));
    }

    public TripFinishedNotificationEvent finishedNotification(TripEntity trip) {
        return new TripFinishedNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                notificationDriver(trip), notificationStudents(trip));
    }

    public StudentJoinedTripNotificationEvent studentJoined(TripEntity trip, NotificationRecipient student) {
        return new StudentJoinedTripNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                notificationDriver(trip), student);
    }

    public StudentLeftTripNotificationEvent studentLeft(TripEntity trip, NotificationRecipient student) {
        return new StudentLeftTripNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                notificationDriver(trip), student);
    }

    public BoardPointArrivalNotificationEvent boardPointArrival(TripEntity trip, com.rota.facil.places.persistence.entitites.BoardPointEntity boardPoint, boolean returnTrip) {
        return new BoardPointArrivalNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                boardPoint.getId(), boardPoint.getName(), returnTrip, notificationDriver(trip), notificationStudentsByBoardPoint(trip, boardPoint.getId(), returnTrip));
    }

    public InstitutionArrivalNotificationEvent institutionArrival(TripEntity trip, com.rota.facil.places.persistence.entitites.InstitutionEntity institution, boolean returnTrip) {
        return new InstitutionArrivalNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                institution.getId(), institution.getName(), returnTrip, notificationDriver(trip), notificationStudentsByInstitution(trip, institution.getId(), returnTrip));
    }

    private List<EmailRecipient> students(TripEntity trip) {
        return tripUserRepository.findAllByTripId(trip.getId()).stream()
                .map(tripUser -> tripUser.getStudent())
                .filter(student -> student != null && student.getEmail() != null && !student.getEmail().isBlank())
                .map(student -> new EmailRecipient(student.getName(), student.getEmail()))
                .toList();
    }

    private EmailRecipient driver(TripEntity trip) {
        if (trip.getVehicle() == null || trip.getVehicle().getDriver() == null) return null;

        var driver = trip.getVehicle().getDriver();
        if (driver.getEmail() == null || driver.getEmail().isBlank()) return null;
        return new EmailRecipient(driver.getName(), driver.getEmail());
    }

    private List<NotificationRecipient> notificationStudents(TripEntity trip) {
        return tripUserRepository.findAllByTripId(trip.getId()).stream()
                .map(tripUser -> tripUser.getStudent())
                .filter(student -> student != null)
                .map(student -> new NotificationRecipient(student.getId(), student.getName()))
                .toList();
    }

    private List<NotificationRecipient> notificationStudentsByBoardPoint(TripEntity trip, java.util.UUID boardPointId, boolean returnTrip) {
        return tripUserRepository.findAllByTripId(trip.getId()).stream()
                .filter(tripUser -> tripUser.getBoardPoint() != null
                        && boardPointId.equals(tripUser.getBoardPoint().getId())
                        && (returnTrip ? tripUser.isReturn_() : tripUser.isGoing()))
                .map(tripUser -> tripUser.getStudent())
                .filter(student -> student != null)
                .map(student -> new NotificationRecipient(student.getId(), student.getName()))
                .distinct()
                .toList();
    }

    private List<NotificationRecipient> notificationStudentsByInstitution(TripEntity trip, java.util.UUID institutionId, boolean returnTrip) {
        return tripUserRepository.findAllByTripId(trip.getId()).stream()
                .filter(tripUser -> tripUser.getInstitution() != null
                        && institutionId.equals(tripUser.getInstitution().getId())
                        && (returnTrip ? tripUser.isReturn_() : tripUser.isGoing()))
                .map(tripUser -> tripUser.getStudent())
                .filter(student -> student != null)
                .map(student -> new NotificationRecipient(student.getId(), student.getName()))
                .distinct()
                .toList();
    }

    private NotificationRecipient notificationDriver(TripEntity trip) {
        if (trip.getVehicle() == null || trip.getVehicle().getDriver() == null) return null;
        var driver = trip.getVehicle().getDriver();
        return new NotificationRecipient(driver.getId(), driver.getName());
    }
}
