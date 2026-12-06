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
class FindVehicleByIdHelperTest {
    @Mock VehicleRepository repository;
    @InjectMocks FindVehicleByIdHelper helper;
    @Test void returnsVehicle() {
        var v = VehicleFixture.vehicle();
        when(repository.findByIdAndPrefectureIdAndActiveTrue(v.getId(), v.getPrefectureId())).thenReturn(Optional.of(v));
        assertSame(v, helper.execute(v.getId(), v.getPrefectureId()));
        verify(repository).findByIdAndPrefectureIdAndActiveTrue(v.getId(), v.getPrefectureId());
    }
    @Test void rejectsMissingVehicle() {
        var v = VehicleFixture.vehicle();
        when(repository.findByIdAndPrefectureIdAndActiveTrue(v.getId(), v.getPrefectureId())).thenReturn(Optional.empty());
        assertThrows(VehicleNotFoundException.class, () -> helper.execute(v.getId(), v.getPrefectureId()));
        verify(repository).findByIdAndPrefectureIdAndActiveTrue(v.getId(), v.getPrefectureId());
    }
}
