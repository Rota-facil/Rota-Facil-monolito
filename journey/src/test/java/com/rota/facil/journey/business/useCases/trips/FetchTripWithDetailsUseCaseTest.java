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
class FetchTripWithDetailsUseCaseTest {
 @Mock FindTripByIdAndPrefectureHelper helper;
 @Mock TripMapper mapper;
 @InjectMocks fetchTripWithDetailsUseCase useCase;
 @Test void returnsDetails() { var u=user(Role.DRIVER); var t=JourneyFixture.trip(); var r=new TripResponseWithDetailsResponse(t.getId(),t.getName(),null,0L,0.0,0.0,t.getCreatedAt(),null,null,t.getActualStatus().name(),null,0,0,null,List.of()); when(helper.execute(t.getId(),u.getPrefecture().getId())).thenReturn(t); when(mapper.mapWithDetails(t)).thenReturn(r); var result=useCase.execute(u,t.getId()); assertEquals(t.getId(),result.id()); assertEquals(t.getName(),result.name()); verify(mapper).mapWithDetails(t); }
 @Test void propagatesMissingTrip() { var u=user(Role.DRIVER); var id=UUID.randomUUID(); when(helper.execute(id,u.getPrefecture().getId())).thenThrow(new TripNotFoundException()); assertThrows(TripNotFoundException.class,()->useCase.execute(u,id)); verifyNoInteractions(mapper); }

}
