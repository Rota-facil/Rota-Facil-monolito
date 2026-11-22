package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.messaging.events.internal.EmailRecipient;
import com.rota.facil.messaging.events.internal.TripCancelledEvent;
import com.rota.facil.messaging.events.internal.TripFinishedEvent;
import com.rota.facil.messaging.events.internal.TripStartedEvent;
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
}
