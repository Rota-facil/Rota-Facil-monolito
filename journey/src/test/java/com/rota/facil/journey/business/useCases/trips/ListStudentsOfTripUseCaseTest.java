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
class ListStudentsOfTripUseCaseTest {
 @Mock TripUserRepository repo;
 @Mock TripUserMapper mapper;
 @InjectMocks ListStudentsOfTripUseCase useCase;
 @Test void listsStudents() { var u=user(Role.DRIVER); var t=JourneyFixture.trip(); var s=TripUserEntity.builder().id(UUID.randomUUID()).trip(t).student(user(Role.STUDENT)).build(); var r=new TripStudentsResponse(s.getId(),null,"Escola","Ponto",s.getPresence().name(),s.getScore(),true,false); when(repo.findAllByTripIdAndDriverIdAndPrefectureId(t.getId(),u.getId(),u.getPrefecture().getId())).thenReturn(List.of(s)); when(mapper.mapTripStudents(s)).thenReturn(r); var result=useCase.execute(u,t.getId()); assertEquals(1,result.size()); assertEquals(s.getId(),result.getFirst().id()); assertEquals(s.getScore(),result.getFirst().score()); verify(mapper).mapTripStudents(s); }
 @Test void returnsEmptyList() { var u=user(Role.DRIVER); var id=UUID.randomUUID(); when(repo.findAllByTripIdAndDriverIdAndPrefectureId(id,u.getId(),u.getPrefecture().getId())).thenReturn(List.of()); assertTrue(useCase.execute(u,id).isEmpty()); verifyNoInteractions(mapper); }

}
