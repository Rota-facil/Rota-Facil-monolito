package com.rota.facil.journey.business.helpers.routes;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.domain.Role;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ValidateUpdateRouteHelperTest {
 @Mock TripRepository repository;
 @InjectMocks ValidateUpdateRouteHelper helper;
 @Test void allowsUpdateWithoutStartedTrips() { UUID id=UUID.randomUUID(); when(repository.countTripsStartedByRouteId(id)).thenReturn(0); assertDoesNotThrow(() -> helper.execute(id)); verify(repository).countTripsStartedByRouteId(id); }
 @Test void rejectsUpdateWithStartedTrips() { UUID id=UUID.randomUUID(); when(repository.countTripsStartedByRouteId(id)).thenReturn(2); assertThrows(UpdateRouteException.class, () -> helper.execute(id)); verify(repository).countTripsStartedByRouteId(id); }
}
