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
class ListTripsTodayUseCaseTest {
 @Mock OSRMHttpClient client;
 @Mock TripRepository repo;
 @Mock TripMapper mapper;
 @InjectMocks ListTripsTodayUseCase useCase;
 @Test void returnsPage() { var u=user(Role.ADMIN); var t=JourneyFixture.trip(); var page=PageRequest.of(0,10); when(repo.findAllPageTodayByPrefectureId(u.getPrefecture().getId(),page)).thenReturn(new PageImpl<>(List.of(t),page,1)); when(mapper.map(t)).thenReturn(response(t)); var result=useCase.execute(u,page); assertEquals(1,result.getTotalElements()); assertEquals(t.getId(),result.getContent().getFirst().id()); verify(mapper).map(t); verifyNoInteractions(client); }
 @Test void returnsEmptyPage() { var u=user(Role.ADMIN); var page=PageRequest.of(0,10); when(repo.findAllPageTodayByPrefectureId(u.getPrefecture().getId(),page)).thenReturn(Page.empty(page)); assertTrue(useCase.execute(u,page).isEmpty()); verifyNoInteractions(mapper,client); }

}
