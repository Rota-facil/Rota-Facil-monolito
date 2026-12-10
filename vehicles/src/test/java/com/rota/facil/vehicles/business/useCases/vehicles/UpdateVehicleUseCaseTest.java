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
class UpdateVehicleUseCaseTest {
    @Mock FindVehicleByIdHelper helper;
    @Mock FindDriverForVehicleUpdateHelper driverHelper;
    @Mock VehicleRepository repository;
    @Mock VehicleMapper mapper;
    @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
    @InjectMocks UpdateVehicleUseCase useCase;
    @Test void updatesVehicle() { var user = VehicleFixture.driver(); var vehicle = VehicleFixture.vehicle(); var pid = user.getPrefecture().getId(); var request=new UpdateVehicleRequest(null,50L,"XYZ1A23",VehicleStatus.OUT_OF_OPERATION); var data=new UpdateVehicleData(request.capacity(),request.plate(),request.status(),null);
        var response=new UpdateVehicleResponse(vehicle.getId(),null,pid,request.capacity(),request.plate(),true,request.status(),vehicle.getVehicleType(),vehicle.getCreatedAt());
        when(helper.execute(vehicle.getId(),pid)).thenReturn(vehicle); when(driverHelper.execute(null,pid,vehicle)).thenReturn(null); when(mapper.map(request,null)).thenReturn(data); when(repository.save(vehicle)).thenReturn(vehicle); when(mapper.mapToUpdateResponse(vehicle)).thenReturn(response);
        var result=useCase.execute(vehicle.getId(),request,user); assertEquals(request.plate(),vehicle.getPlate()); assertEquals(request.capacity(),vehicle.getCapacity()); assertEquals(vehicle.getPlate(),result.plate()); verify(repository).save(vehicle); verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class));
    }
    @Test void rejectsMissingVehicle() { var user = VehicleFixture.driver(); var vehicle = VehicleFixture.vehicle(); var pid = user.getPrefecture().getId(); var request=new UpdateVehicleRequest(null,50L,"XYZ1A23",VehicleStatus.OUT_OF_OPERATION); when(helper.execute(vehicle.getId(),pid)).thenThrow(new VehicleNotFoundException()); assertThrows(VehicleNotFoundException.class,()->useCase.execute(vehicle.getId(),request,user)); verifyNoInteractions(driverHelper,repository,mapper,auditEventRequestedEventSend); }
}
