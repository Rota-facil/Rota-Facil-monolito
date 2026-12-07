package com.rota.facil.vehicles.persistence.entities;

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

class VehicleEntityTest {
    @Test void updatesFieldsAndDriver() {
        var v = VehicleFixture.vehicle(); var d = VehicleFixture.driver();
        v.update(new UpdateVehicleData(50L, "XYZ1A23", VehicleStatus.OUT_OF_OPERATION, d));
        assertEquals(50L, v.getCapacity()); assertEquals("XYZ1A23", v.getPlate());
        assertSame(d, v.getDriver()); assertEquals(VehicleStatus.OUT_OF_OPERATION, v.getStatus());
    }
    @Test void preservesFieldsWhenNull() {
        var v = VehicleFixture.vehicle();
        v.update(new UpdateVehicleData(null, null, null, null));
        assertEquals(40L, v.getCapacity()); assertEquals("ABC1D23", v.getPlate());
        assertEquals(VehicleStatus.OUT_OF_OPERATION, v.getStatus());
    }
    @Test void rejectsDriverChangeInOperation() {
        var v = VehicleFixture.vehicle(); v.setStatus(VehicleStatus.OPERATION);
        assertThrows(VehicleInOperationException.class, () -> v.update(new UpdateVehicleData(null,null,null,VehicleFixture.driver())));
        assertNull(v.getDriver());
    }
    @Test void deactivatesAvailableVehicle() {
        var v = VehicleFixture.vehicle(); v.setDriver(VehicleFixture.driver()); v.deactivate();
        assertFalse(v.isActive()); assertNull(v.getDriver());
    }
    @Test void rejectsDeactivationInOperation() {
        var v = VehicleFixture.vehicle(); v.setStatus(VehicleStatus.OPERATION);
        assertThrows(VehicleInOperationException.class, v::deactivate); assertTrue(v.isActive());
    }
    @Test void movesOutOfOperation() {
        var v = VehicleFixture.vehicle(); v.setStatus(VehicleStatus.OPERATION); assertTrue(v.inOperation());
        v.moveToOutOperation(); assertFalse(v.inOperation()); assertEquals(VehicleStatus.OUT_OF_OPERATION,v.getStatus());
    }
}
