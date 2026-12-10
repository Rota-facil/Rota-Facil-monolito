package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.journey.domain.Presence;
import com.rota.facil.journey.http.dto.request.routes.UserLocationCheakinRequest;
import com.rota.facil.journey.http.exceptions.TripUserNotFoundExeption;
import com.rota.facil.journey.persistence.entities.TripUserEntity;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ValidateCheckinUseCase {
    private final TripUserRepository tripUserRepository;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    public void execute(UUID tripId, UserEntity currentUser, UserLocationCheakinRequest request) {
        TripUserEntity tripUser = this.tripUserRepository.findTripNotStartedByLatitudeAndLongitude(tripId, request.latitude(), request.longitude(), currentUser.getId())
                .orElseThrow(TripUserNotFoundExeption::new);

        var before = AuditDetails.snapshot("presence", tripUser.getPresence());
        tripUser.setPresence(Presence.CHECKIN);

        this.tripUserRepository.save(tripUser);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "STUDENT_CHECKIN", "TRIP", tripId, currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "realizou check-in na viagem",
                        tripUser.getTrip() == null ? null : tripUser.getTrip().getName(), tripId), before,
                java.util.Map.of("presence", "CHECKIN"), java.util.List.of("presence")
        ));
    }
}
