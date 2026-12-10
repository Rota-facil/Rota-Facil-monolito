package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.journey.business.helpers.routes.FindRouteByIdAndPrefectureIdHelper;
import com.rota.facil.journey.business.helpers.routes.ValidateUpdateRouteHelper;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.persistence.repositories.RouteRecurringRepository;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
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
class DeactivateRouteUseCaseTest {
@Mock RouteRecurringRepository routeRecurringRepository;
@Mock ValidateUpdateRouteHelper validateUpdateRouteHelper;
@Mock FindRouteByIdAndPrefectureIdHelper findRouteByIdAndPrefectureIdHelper;
@Mock RouteRepository routeRepository;
@Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@InjectMocks DeactivateRouteUseCase useCase;
private UserEntity user(RouteEntity r) { return UserEntity.builder().id(UUID.randomUUID()).name("Gestor").email("gestor@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(r.getPrefectureId()).build()).build(); }
private RouteResponse response(RouteEntity r) { return new RouteResponse(r.getId(),r.getName(),r.getShift(),r.getGoing(),r.getReturn_(),r.getGoingFinish(),r.getReturnFinish(),r.getPrefectureId(),Set.of(),r.getCreatedAt(),List.of(),List.of(),List.of()); }
@Test void deactivatesRoute() { var r=JourneyFixture.route(); var u=user(r); when(findRouteByIdAndPrefectureIdHelper.execute(r.getId(),r.getPrefectureId())).thenReturn(r); useCase.execute(u,r.getId()); assertFalse(r.getActive()); verify(validateUpdateRouteHelper).execute(r.getId()); verify(routeRecurringRepository).deleteAllByRouteId(r.getId()); verify(routeRepository).save(r); verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class)); }
@Test void rejectsMissingRoute() { var r=JourneyFixture.route(); var u=user(r); when(findRouteByIdAndPrefectureIdHelper.execute(r.getId(),r.getPrefectureId())).thenThrow(new RouteNotFoundException()); assertThrows(RouteNotFoundException.class,()->useCase.execute(u,r.getId())); verifyNoInteractions(routeRepository,routeRecurringRepository,auditEventRequestedEventSend); }
}
