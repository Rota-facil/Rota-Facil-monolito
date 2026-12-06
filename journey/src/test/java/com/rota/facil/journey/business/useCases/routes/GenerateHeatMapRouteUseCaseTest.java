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
class GenerateHeatMapRouteUseCaseTest {
 @Mock RouteRepository routes; @Mock TripUserRepository trips; @Mock IntelligenceHttpClient client; @InjectMocks GenerateHeatMapRouteUseCase useCase;
 @Test void returnsGeneratedHeatMap() { UserEntity user = UserEntity.builder().id(UUID.randomUUID()).email("teste@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build(); UUID prefectureId = user.getPrefecture().getId(); UUID routeId = UUID.randomUUID(); when(routes.findById(routeId)).thenReturn(Optional.of(JourneyFixture.route())); var points=List.of(new PointRequest(-6.1,-38.1)); when(trips.findAllStudentsBoardPointsPointsSelectByRouteId(routeId)).thenReturn(points); var request=new RouteHeatMapRequest(new RouteHeatMapCurrentUserRequest(user.getId(),prefectureId,user.getEmail(),user.getRole().name()),routeId,points); when(client.generateHeatMapRoute(request)).thenReturn(new HeatpMapResponse("https://example.com/map")); assertEquals("https://example.com/map",useCase.execute(routeId,user).preSignedUrlHeatMap()); verify(client).generateHeatMapRoute(request); }
 @Test void rejectsMissingRoute() { UserEntity user = UserEntity.builder().id(UUID.randomUUID()).email("teste@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build(); UUID prefectureId = user.getPrefecture().getId(); UUID routeId = UUID.randomUUID(); when(routes.findById(routeId)).thenReturn(Optional.empty()); assertThrows(RouteNotFoundException.class,()->useCase.execute(routeId,user)); verifyNoInteractions(trips,client); }
 @Test void rejectsRouteWithoutPoints() { UserEntity user = UserEntity.builder().id(UUID.randomUUID()).email("teste@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build(); UUID prefectureId = user.getPrefecture().getId(); UUID routeId = UUID.randomUUID(); when(routes.findById(routeId)).thenReturn(Optional.of(JourneyFixture.route())); when(trips.findAllStudentsBoardPointsPointsSelectByRouteId(routeId)).thenReturn(List.of()); assertThrows(IllegalStateException.class,()->useCase.execute(routeId,user)); verifyNoInteractions(client); }
}
