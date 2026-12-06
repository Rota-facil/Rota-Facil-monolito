package com.rota.facil.journey.business.useCases.trips;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.journey.persistence.mappers.*;
import com.rota.facil.journey.http.dto.response.trips.*;
import com.rota.facil.journey.http.dto.request.trips.CancelTripRequest;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.journey.business.helpers.trips.*;
import com.rota.facil.journey.domain.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.domain.*;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.domain.VehicleStatus;
import com.rota.facil.messaging.events.internal.*;
import com.rota.facil.client.http.controllers.OSRMHttpClient;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import static com.rota.facil.journey.business.useCases.trips.TripUseCaseFixture.*;
@ExtendWith(MockitoExtension.class)
class ListMyTripsTodayUseCaseTest {
 @Mock TripUserRepository students;
 @Mock TripRepository repo;
 @Mock TripMapper mapper;
 @InjectMocks ListMyTripsTodayUseCase useCase;
 @Test void listsDriverTrips() { var u=user(Role.DRIVER); var t=JourneyFixture.trip(); when(repo.findALLByDriverIdAndPrefectureId(u.getId(),u.getPrefecture().getId())).thenReturn(List.of(t)); when(mapper.map(t)).thenReturn(response(t)); var result=useCase.execute(u); assertEquals(1,result.size()); assertEquals(t.getId(),result.getFirst().id()); verifyNoInteractions(students); }
 @Test void listsStudentTrips() { var u=user(Role.STUDENT); var t=JourneyFixture.trip(); when(students.findAllTripsByStudentIdAndPrefectureId(u.getId(),u.getPrefecture().getId())).thenReturn(List.of(t)); when(mapper.map(t)).thenReturn(response(t)); assertEquals(t.getName(),useCase.execute(u).getFirst().name()); verifyNoInteractions(repo); }
 @Test void rejectsOtherRole() { assertThrows(RuntimeException.class,()->useCase.execute(user(Role.ADMIN))); verifyNoInteractions(repo,students,mapper); }

}
