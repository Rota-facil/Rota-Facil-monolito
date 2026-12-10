package com.rota.facil.vehicles.business.useCases.vehicles;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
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
class CreateVehicleUseCaseTest {
    @Mock UserRepository users;
    @Mock VehicleRepository repository;
    @Mock VehicleMapper mapper;
    @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
    @InjectMocks CreateVehicleUseCase useCase;
    @Test void createsWithoutDriver() { var user = VehicleFixture.driver(); var vehicle = VehicleFixture.vehicle(); var pid = user.getPrefecture().getId(); var response = new CreateVehicleResponse(vehicle.getId(), null, pid, vehicle.getCapacity(), vehicle.getPlate(), vehicle.isActive(), vehicle.getVehicleType(), vehicle.getStatus(), vehicle.getCreatedAt().toString());
        var request = new CreateVehicleRequest(null,vehicle.getCapacity(),vehicle.getPlate(),vehicle.getVehicleType());
        when(mapper.map(request)).thenReturn(vehicle); when(repository.save(vehicle)).thenReturn(vehicle); when(mapper.map(vehicle)).thenReturn(response);
        var result=useCase.execute(request,user); assertEquals(request.plate(),result.plate()); assertEquals(request.capacity(),result.capacity()); assertEquals(pid,vehicle.getPrefectureId()); verify(repository).save(vehicle); verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class)); verifyNoInteractions(users);
    }
    @Test void rejectsMissingDriver() { var user = VehicleFixture.driver(); var vehicle = VehicleFixture.vehicle(); var pid = user.getPrefecture().getId(); var request=new CreateVehicleRequest(user.getId(),40L,vehicle.getPlate(),vehicle.getVehicleType()); when(mapper.map(request)).thenReturn(vehicle); when(users.findDriverByIdAndPrefectureIdActive(user.getId(),pid)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundExceptions.class,()->useCase.execute(request,user)); verifyNoInteractions(repository,auditEventRequestedEventSend);
    }
}
