package com.rota.facil.journey.business.useCases.routes;
import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.http.dto.response.routes.RouteResponse;
import com.rota.facil.journey.persistence.mappers.RouteMapper;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.journey.http.dto.response.routes.*;
import com.rota.facil.journey.domain.*;
import com.rota.facil.users.domain.Role;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import java.util.*;
import java.time.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(MockitoExtension.class)
class ListRoutesUseCaseTest {
@Mock RouteRepository routeRepository;
@Mock RouteMapper routeMapper;
@InjectMocks ListRoutesUseCase useCase;
private UserEntity user(RouteEntity r) { return UserEntity.builder().id(UUID.randomUUID()).name("Gestor").email("gestor@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(r.getPrefectureId()).build()).build(); }
private RouteResponse response(RouteEntity r) { return new RouteResponse(r.getId(),r.getName(),r.getShift(),r.getGoing(),r.getReturn_(),r.getGoingFinish(),r.getReturnFinish(),r.getPrefectureId(),Set.of(),r.getCreatedAt(),List.of(),List.of(),List.of()); }
@Test void returnsMappedPage() { var r=JourneyFixture.route(); var u=user(r); var p=org.springframework.data.domain.PageRequest.of(0,10); when(routeRepository.findAllByPrefectureIdAndActive(r.getPrefectureId(),p)).thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(r))); when(routeMapper.map(r)).thenReturn(response(r)); var result=useCase.execute(u,p); assertEquals(1,result.getTotalElements()); assertEquals(r.getId(),result.getContent().getFirst().id()); verify(routeMapper).map(r); }
@Test void returnsEmptyPage() { var r=JourneyFixture.route(); var p=org.springframework.data.domain.PageRequest.of(0,10); when(routeRepository.findAllByPrefectureIdAndActive(r.getPrefectureId(),p)).thenReturn(Page.empty()); assertTrue(useCase.execute(user(r),p).isEmpty()); verifyNoInteractions(routeMapper); }
}
