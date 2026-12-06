package com.rota.facil.journey.business.useCases.routes;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.client.http.dto.request.heatMaps.*;
import com.rota.facil.client.http.dto.response.heatMaps.*;
import com.rota.facil.client.http.controllers.IntelligenceHttpClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ListRouteHeatMapPointsUseCaseTest {
 @Mock RouteRepository routes; @Mock TripUserRepository trips; @InjectMocks ListRouteHeatMapPointsUseCase useCase;
 @Test void returnsPointsForPrefectureRoute() { UserEntity user = UserEntity.builder().id(UUID.randomUUID()).email("teste@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build(); UUID prefectureId = user.getPrefecture().getId(); UUID routeId = UUID.randomUUID(); RouteEntity route=JourneyFixture.route(); when(routes.findByIdAndPrefectureId(routeId,prefectureId)).thenReturn(route); PointRequest point=new PointRequest(-6.1,-38.1); when(trips.findAllStudentsBoardPointsPointsSelectByRouteId(routeId)).thenReturn(List.of(point)); var result=useCase.execute(routeId,user); assertEquals(List.of(point),result); verify(routes).findByIdAndPrefectureId(routeId,prefectureId); verify(trips).findAllStudentsBoardPointsPointsSelectByRouteId(routeId); }
 @Test void rejectsMissingRoute() { UserEntity user = UserEntity.builder().id(UUID.randomUUID()).email("teste@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build(); UUID prefectureId = user.getPrefecture().getId(); UUID routeId = UUID.randomUUID(); when(routes.findByIdAndPrefectureId(routeId,prefectureId)).thenReturn(null); assertThrows(RouteNotFoundException.class,()->useCase.execute(routeId,user)); verifyNoInteractions(trips); }
}
