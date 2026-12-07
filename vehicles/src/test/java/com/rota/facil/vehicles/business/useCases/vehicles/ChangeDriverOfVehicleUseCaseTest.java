package com.rota.facil.vehicles.business.useCases.vehicles;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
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
class ChangeDriverOfVehicleUseCaseTest {
    @Mock UserRepository users;
    @Mock VehicleRepository repository;
    @Mock VehicleMapper mapper;
    @InjectMocks ChangeDriverOfVehicleUseCase useCase;
    @Test void removesDriver() { var user = VehicleFixture.driver(); var vehicle = VehicleFixture.vehicle(); var pid = user.getPrefecture().getId(); var response = new VehicleResponse(vehicle.getId(), null, pid, vehicle.getCapacity(), vehicle.getPlate(), vehicle.isActive(), vehicle.getStatus(), vehicle.getVehicleType(), vehicle.getCreatedAt().toString()); vehicle.setDriver(user); var request=new ChangeDriverOfVehicleRequest(null); when(repository.findByIdAndPrefectureId(vehicle.getId(),pid)).thenReturn(Optional.of(vehicle)); when(repository.save(vehicle)).thenReturn(vehicle); when(mapper.mapResponse(vehicle)).thenReturn(response);
        var result=useCase.execute(user,vehicle.getId(),request); assertNull(vehicle.getDriver()); assertNull(result.driver()); assertEquals(vehicle.getId(),result.id()); verify(repository).save(vehicle); verifyNoInteractions(users);
    }
    @Test void rejectsOperatingVehicle() { var user = VehicleFixture.driver(); var vehicle = VehicleFixture.vehicle(); var pid = user.getPrefecture().getId(); vehicle.setStatus(VehicleStatus.OPERATION); when(repository.findByIdAndPrefectureId(vehicle.getId(),pid)).thenReturn(Optional.of(vehicle)); assertThrows(ChangeDriverOfVehicleException.class,()->useCase.execute(user,vehicle.getId(),new ChangeDriverOfVehicleRequest(null))); verify(repository,never()).save(any()); verifyNoInteractions(users,mapper); }
}
