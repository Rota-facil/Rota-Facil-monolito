package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.TripCancelledEventSend;
import com.rota.facil.messaging.send.TripCancelledNotificationEventSend;
import com.rota.facil.journey.business.helpers.trips.TripNotificationEventFactory;
import com.rota.facil.journey.domain.Delay;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.http.exceptions.TripAlreadyCancelledException;
import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.http.dto.request.trips.CancelTripRequest;
import com.rota.facil.journey.http.dto.response.trips.TripResponse;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.entities.TripStatusEntity;
import com.rota.facil.journey.persistence.mappers.TripMapper;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class CancelTripUseCase {
    private final TripRepository tripRepository;
    private final TripMapper tripMapper;
    private final TripNotificationEventFactory tripNotificationEventFactory;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;
    private final TripCancelledEventSend tripCancelledEventSend;
    private final TripCancelledNotificationEventSend tripCancelledNotificationEventSend;

    @Transactional
    public TripResponse execute(UserEntity currentUser, UUID tripId, CancelTripRequest request) {
        TripEntity trip = tripRepository.findTripByIdAndPrefectureIdAndDriverId(
                        tripId, currentUser.getPrefecture().getId(), currentUser.getId())
                .orElseThrow(TripNotFoundException::new);

        if (Progress.CANCELLED.equals(trip.getActualStatus())) {
            throw new TripAlreadyCancelledException();
        }

        var before = AuditDetails.snapshot("status", trip.getActualStatus(), "reasonOfCancellation", trip.getReasonOfCancellation());

        TripStatusEntity status = TripStatusEntity.builder()
                .trip(trip)
                .delay(Delay.PUNCTUAL)
                .progress(Progress.CANCELLED)
                .description(Progress.CANCELLED.getTitle())
                .build();

        if (trip.getTripStatus() == null) trip.setTripStatus(new ArrayList<>());
        trip.getTripStatus().add(status);
        trip.setActualStatus(Progress.CANCELLED);
        trip.setReasonOfCancellation(request.reasonOfCancellation());
        trip.getVehicle().setStatus(com.rota.facil.vehicles.domain.VehicleStatus.OUT_OF_OPERATION);
        currentUser.moveToAvailable();

        TripEntity savedTrip = tripRepository.save(trip);
        tripCancelledEventSend.execute(this.tripNotificationEventFactory.cancelled(savedTrip));
        tripCancelledNotificationEventSend.execute(this.tripNotificationEventFactory.cancelledNotification(savedTrip));
        var after = AuditDetails.snapshot("status", savedTrip.getActualStatus(), "reasonOfCancellation", savedTrip.getReasonOfCancellation());
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "UPDATE", "TRIP", savedTrip.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "cancelou a viagem", savedTrip.getName(), savedTrip.getId())
                        + " Motivo: " + request.reasonOfCancellation() + ".",
                before, after, AuditDetails.changedFields(before, after)
        ));
        return tripMapper.map(savedTrip);
    }
}
