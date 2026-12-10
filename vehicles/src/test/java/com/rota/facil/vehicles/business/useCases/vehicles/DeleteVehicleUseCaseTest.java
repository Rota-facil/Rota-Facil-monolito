package com.rota.facil.vehicles.business.useCases.vehicles;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.VehicleDeletedEventSend;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.rota.facil.vehicles.fixture.VehicleFixture;
import com.rota.facil.vehicles.business.helpers.*;
import com.rota.facil.vehicles.domain.*;
import com.rota.facil.vehicles.http.dto.request.vehicles.*;
import com.rota.facil.vehicles.http.dto.response.vehicles.*;
import com.rota.facil.vehicles.http.exceptions.*;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.persistence.mappers.VehicleMapper;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.messaging.events.internal.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteVehicleUseCaseTest {
    @Mock FindAnyVehicleByIdHelper helper;
    @Mock VehicleRepository repository;
    @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@Mock private VehicleDeletedEventSend vehicleDeletedEventSend;
    @InjectMocks DeleteVehicleUseCase useCase;
    @Test void deactivatesVehicle() { var user = VehicleFixture.driver(); var vehicle = VehicleFixture.vehicle(); var pid = user.getPrefecture().getId(); vehicle.setDriver(user); when(helper.execute(vehicle.getId(),pid)).thenReturn(vehicle);
        useCase.execute(vehicle.getId(),user); assertFalse(vehicle.isActive()); assertNull(vehicle.getDriver()); verify(repository).save(vehicle); verify(vehicleDeletedEventSend).execute(any(VehicleDeletedEvent.class)); verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class));
    }
    @Test void rejectsOperatingVehicle() { var user = VehicleFixture.driver(); var vehicle = VehicleFixture.vehicle(); var pid = user.getPrefecture().getId(); vehicle.setStatus(VehicleStatus.OPERATION); when(helper.execute(vehicle.getId(),pid)).thenReturn(vehicle);
        assertThrows(VehicleInOperationException.class,()->useCase.execute(vehicle.getId(),user)); assertTrue(vehicle.isActive()); verifyNoInteractions(repository,auditEventRequestedEventSend, vehicleDeletedEventSend);
    }
}
