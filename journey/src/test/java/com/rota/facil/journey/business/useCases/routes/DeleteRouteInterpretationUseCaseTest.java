package com.rota.facil.journey.business.useCases.routes;
import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.business.helpers.routes.FindRouteByIdAndPrefectureIdHelper;
import com.rota.facil.journey.http.exceptions.RouteNotFoundException;
import com.rota.facil.journey.persistence.entities.RouteInterpretationEntity;
import com.rota.facil.journey.persistence.repositories.RouteInterpretationRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import java.util.UUID;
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
class DeleteRouteInterpretationUseCaseTest {
@Mock FindRouteByIdAndPrefectureIdHelper findRoute;
@Mock RouteInterpretationRepository interpretationRepository;
@InjectMocks DeleteRouteInterpretationUseCase useCase;
private UserEntity user(RouteEntity r) { return UserEntity.builder().id(UUID.randomUUID()).name("Gestor").email("gestor@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(r.getPrefectureId()).build()).build(); }
private RouteResponse response(RouteEntity r) { return new RouteResponse(r.getId(),r.getName(),r.getShift(),r.getGoing(),r.getReturn_(),r.getGoingFinish(),r.getReturnFinish(),r.getPrefectureId(),Set.of(),r.getCreatedAt(),List.of(),List.of(),List.of()); }
@Test void deletesMatchingInterpretation() { var r=JourneyFixture.route(); var id=UUID.randomUUID(); var i=RouteInterpretationEntity.builder().route(r).build(); when(interpretationRepository.findById(id)).thenReturn(Optional.of(i)); useCase.execute(r.getId(),id,user(r)); verify(findRoute).execute(r.getId(),r.getPrefectureId()); verify(interpretationRepository).delete(i); }
@Test void rejectsMissingInterpretation() { var r=JourneyFixture.route(); var id=UUID.randomUUID(); when(interpretationRepository.findById(id)).thenReturn(Optional.empty()); assertThrows(RouteNotFoundException.class,()->useCase.execute(r.getId(),id,user(r))); verify(interpretationRepository,never()).delete(any()); }
}
