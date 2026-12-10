package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ValidateTripStartAccessHelperTest {
    private final ValidateTripStartAccessHelper helper = new ValidateTripStartAccessHelper();
    @Test void shouldAllowAssignedDriverAndSamePrefectureAdminOnly() {
        var prefecture = PrefectureEntity.builder().id(UUID.randomUUID()).build();
        var driver = UserEntity.builder().id(UUID.randomUUID()).role(Role.DRIVER).prefecture(prefecture).build();
        var trip = TripEntity.builder().prefectureId(prefecture.getId()).vehicle(VehicleEntity.builder().driver(driver).build()).build();
        assertDoesNotThrow(() -> helper.execute(trip, driver));
        var other = UserEntity.builder().id(UUID.randomUUID()).role(Role.DRIVER).prefecture(prefecture).build();
        assertThrows(TripNotFoundException.class, () -> helper.execute(trip, other));
        other.setRole(Role.STUDENT);
        assertThrows(TripNotFoundException.class, () -> helper.execute(trip, other));
        other.setRole(Role.ADMIN);
        assertDoesNotThrow(() -> helper.execute(trip, other));
        other.setPrefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build());
        assertThrows(TripNotFoundException.class, () -> helper.execute(trip, other));
        trip.deactivate();
        assertThrows(TripNotFoundException.class, () -> helper.execute(trip, driver));
    }
}
