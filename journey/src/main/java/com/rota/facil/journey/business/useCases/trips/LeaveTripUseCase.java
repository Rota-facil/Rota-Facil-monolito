package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.StudentLeftTripNotificationEventSend;
import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.business.helpers.trips.TripNotificationEventFactory;
import com.rota.facil.journey.domain.Presence;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.http.exceptions.TripUserNotFoundExeption;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.entities.TripUserEntity;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.messaging.events.internal.NotificationRecipient;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class LeaveTripUseCase {
    private final TripRepository tripRepository;
    private final TripUserRepository tripUserRepository;
    private final TripNotificationEventFactory tripNotificationEventFactory;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;
    private final StudentLeftTripNotificationEventSend studentLeftTripNotificationEventSend;

    @Transactional
    public void execute(UUID tripId, UserEntity currentUser) {
        TripEntity trip = tripRepository.findByIdAndPrefectureIdForUpdate(tripId, currentUser.getPrefecture().getId())
                .orElseThrow(TripNotFoundException::new);
        TripUserEntity tripUser = tripUserRepository.findByTripIdAndUserId(tripId, currentUser.getId())
                .orElseThrow(TripUserNotFoundExeption::new);

        var before = AuditDetails.snapshot("presence", tripUser.getPresence());
        if (Progress.NOT_STARTED.equals(trip.getActualStatus())) {
            tripUserRepository.delete(tripUser);
            trip.decreaseStudents();
            tripRepository.save(trip);
        } else {
            tripUser.setPresence(Presence.ABSENT);
            tripUserRepository.save(tripUser);
        }

        studentLeftTripNotificationEventSend.execute(tripNotificationEventFactory.studentLeft(
                trip, new NotificationRecipient(currentUser.getId(), currentUser.getName())));
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "STUDENT_LEFT_TRIP", "TRIP", trip.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "saiu da viagem", trip.getName(), trip.getId())
                        + (Progress.NOT_STARTED.equals(trip.getActualStatus()) ? " Inscrição removida antes do início." : " Presença marcada como falta."), before,
                java.util.Map.of("presence", Progress.NOT_STARTED.equals(trip.getActualStatus()) ? "REMOVED" : "ABSENT"),
                java.util.List.of("presence")
        ));
    }
}
