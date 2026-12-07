package com.rota.facil.vehicles.business.helpers;

import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import com.rota.facil.vehicles.http.exceptions.*;
import com.rota.facil.vehicles.domain.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.domain.*;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.vehicles.fixture.VehicleFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FindDriverForVehicleUpdateHelperTest {
    @Mock UserRepository users;
    @Mock VehicleRepository vehicles;
    @InjectMocks FindDriverForVehicleUpdateHelper helper;
    @Test void acceptsNullDriver() {
        var v = VehicleFixture.vehicle();
        assertNull(helper.execute(null, v.getPrefectureId(), v));
        verifyNoInteractions(users, vehicles);
    }
    @Test void retainsCurrentDriver() {
        var v = VehicleFixture.vehicle(); var d = VehicleFixture.driver(); v.setDriver(d);
        assertSame(d, helper.execute(d.getId(), v.getPrefectureId(), v));
        verifyNoInteractions(users, vehicles);
    }
    @Test void acceptsAvailableDriver() {
        var v = VehicleFixture.vehicle(); var d = VehicleFixture.driver();
        when(users.findByIdAndPrefectureId(d.getId(), v.getPrefectureId())).thenReturn(Optional.of(d));
        when(vehicles.findByDriverIdAndActiveTrue(d.getId())).thenReturn(Optional.empty());
        assertSame(d, helper.execute(d.getId(), v.getPrefectureId(), v));
        verify(users).findByIdAndPrefectureId(d.getId(), v.getPrefectureId());
        verify(vehicles).findByDriverIdAndActiveTrue(d.getId());
    }
    @Test void rejectsMissingDriver() {
        var v = VehicleFixture.vehicle(); var d = VehicleFixture.driver();
        when(users.findByIdAndPrefectureId(d.getId(), v.getPrefectureId())).thenReturn(Optional.empty());
        assertThrows(UserNotFoundExceptions.class, () -> helper.execute(d.getId(), v.getPrefectureId(), v));
        verifyNoInteractions(vehicles);
    }
    @Test void rejectsStudent() {
        var v = VehicleFixture.vehicle(); var d = VehicleFixture.driver(); d.setRole(Role.STUDENT);
        when(users.findByIdAndPrefectureId(d.getId(), v.getPrefectureId())).thenReturn(Optional.of(d));
        assertThrows(UserNotFoundExceptions.class, () -> helper.execute(d.getId(), v.getPrefectureId(), v));
        verifyNoInteractions(vehicles);
    }
    @Test void rejectsDriverOnRoute() {
        var v = VehicleFixture.vehicle(); var d = VehicleFixture.driver(); d.setStatus(UserStatus.ON_ROUTE);
        when(users.findByIdAndPrefectureId(d.getId(), v.getPrefectureId())).thenReturn(Optional.of(d));
        assertThrows(DriverIsOnRouteException.class, () -> helper.execute(d.getId(), v.getPrefectureId(), v));
        verifyNoInteractions(vehicles);
    }
    @Test void rejectsDriverAssignedElsewhere() {
        var v = VehicleFixture.vehicle(); var d = VehicleFixture.driver();
        when(users.findByIdAndPrefectureId(d.getId(), v.getPrefectureId())).thenReturn(Optional.of(d));
        when(vehicles.findByDriverIdAndActiveTrue(d.getId())).thenReturn(Optional.of(VehicleFixture.vehicle()));
        assertThrows(DriverAlreadyHasVehicleException.class, () -> helper.execute(d.getId(), v.getPrefectureId(), v));
        verify(vehicles).findByDriverIdAndActiveTrue(d.getId());
    }
}
