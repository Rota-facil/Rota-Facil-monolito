package com.rota.facil.journey.business.useCases.metrics;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class FetchMetricsUseCaseTest {
 @Mock RouteRepository routes; @Mock TripRepository trips; @Mock UserRepository users; @Mock VehicleRepository vehicles; @InjectMocks FetchMetricsUseCase useCase;
 @Test void aggregatesTripStatusesAndStudents() { UserEntity user = UserEntity.builder().id(UUID.randomUUID()).email("teste@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build(); UUID prefectureId = user.getPrefecture().getId(); UUID routeId = UUID.randomUUID(); when(trips.findAllTodayByPrefectureId(prefectureId)).thenReturn(List.of(TripEntity.builder().actualStatus(Progress.RETURN_FINISHED).students(8L).build(),TripEntity.builder().actualStatus(Progress.STARTED).students(2L).build(),TripEntity.builder().actualStatus(Progress.CANCELLED).build(),TripEntity.builder().build())); when(trips.countByPrefectureIdAndActualStatus(prefectureId,Progress.CANCELLED)).thenReturn(3L); when(routes.countByPrefectureIdAndActiveTrue(prefectureId)).thenReturn(5L); when(users.countByPrefectureIdAndRoleAndActiveTrue(prefectureId,Role.STUDENT)).thenReturn(20L); when(users.countByPrefectureIdAndRoleAndActiveTrue(prefectureId,Role.DRIVER)).thenReturn(4L); when(vehicles.countByPrefectureIdAndActiveTrue(prefectureId)).thenReturn(6L); var r=useCase.execute(user); assertEquals(new com.rota.facil.journey.http.dto.response.metrics.MetricResponse(5,4,3,20,4,6,2,50.0,8,1,1,1,1),r); verify(trips).findAllTodayByPrefectureId(prefectureId); verify(vehicles).countByPrefectureIdAndActiveTrue(prefectureId); }
 @Test void returnsZeroMetricsWithoutTrips() { UserEntity user = UserEntity.builder().id(UUID.randomUUID()).email("teste@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build(); UUID prefectureId = user.getPrefecture().getId(); UUID routeId = UUID.randomUUID(); when(trips.findAllTodayByPrefectureId(prefectureId)).thenReturn(List.of()); var r=useCase.execute(user); assertEquals(new com.rota.facil.journey.http.dto.response.metrics.MetricResponse(0,0,0,0,0,0,0,0.0,0,0,0,0,0),r); verify(trips).findAllTodayByPrefectureId(prefectureId); }
}
