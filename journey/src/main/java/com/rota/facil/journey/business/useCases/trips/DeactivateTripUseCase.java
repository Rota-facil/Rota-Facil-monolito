package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.http.exceptions.DeactivateTripExceptions;
import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeactivateTripUseCase {
    private final TripRepository tripRepository;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    @Transactional
    public void execute(UUID tripId, UserEntity currentUser) {
        TripEntity tripFound = this.tripRepository.findByIdAndPrefectureIdForUpdate(tripId, currentUser.getPrefecture().getId())
                .orElseThrow(TripNotFoundException::new);

        if (!tripFound.getActualStatus().equals(Progress.CANCELLED) && !tripFound.getActualStatus().equals(Progress.NOT_STARTED)) {
            throw new DeactivateTripExceptions("Só é possível desativar uma viagem que ainda não começou ou foi cancelada");
        }

        boolean activeBefore = tripFound.isActive();
        tripFound.deactivate();
        this.tripRepository.save(tripFound);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "DELETE", "TRIP", tripFound.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "desativou a viagem", tripFound.getName(), tripFound.getId()), java.util.Map.of("active", activeBefore),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
