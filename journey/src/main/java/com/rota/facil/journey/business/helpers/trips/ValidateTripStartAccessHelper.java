package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
public class ValidateTripStartAccessHelper {
    public void execute(TripEntity trip, UserEntity user) {
        boolean samePrefecture = Objects.equals(trip.getPrefectureId(), user.getPrefecture().getId());
        boolean assignedDriver = user.getRole() == Role.DRIVER && trip.getVehicle() != null
                && trip.getVehicle().getDriver() != null
                && Objects.equals(trip.getVehicle().getDriver().getId(), user.getId());
        if (!trip.isActive() || !samePrefecture || (user.getRole() != Role.ADMIN && !assignedDriver)) {
            throw new TripNotFoundException();
        }
    }
}
