package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;

import com.rota.facil.journey.domain.Presence;
import com.rota.facil.journey.http.dto.request.routes.UserLocationCheakinRequest;
import com.rota.facil.journey.http.exceptions.TripUserNotFoundExeption;
import com.rota.facil.journey.persistence.entities.TripUserEntity;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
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
class ValidateCheckinUseCaseTest {
@Mock TripUserRepository tripUserRepository;
@Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@InjectMocks ValidateCheckinUseCase useCase;
private UserEntity user(RouteEntity r) { return UserEntity.builder().id(UUID.randomUUID()).name("Gestor").email("gestor@example.com").role(Role.ADMIN).prefecture(PrefectureEntity.builder().id(r.getPrefectureId()).build()).build(); }
private RouteResponse response(RouteEntity r) { return new RouteResponse(r.getId(),r.getName(),r.getShift(),r.getGoing(),r.getReturn_(),r.getGoingFinish(),r.getReturnFinish(),r.getPrefectureId(),Set.of(),r.getCreatedAt(),List.of(),List.of(),List.of()); }
@Test void savesCheckin() { var r=JourneyFixture.route(); var u=user(r); var req=new UserLocationCheakinRequest(-6.1,-38.2); var t=new TripUserEntity(); when(tripUserRepository.findTripNotStartedByLatitudeAndLongitude(r.getId(),req.latitude(),req.longitude(),u.getId())).thenReturn(Optional.of(t)); useCase.execute(r.getId(),u,req); assertEquals(Presence.CHECKIN,t.getPresence()); verify(tripUserRepository).save(t); verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class)); }
@Test void rejectsMissingStudent() { var r=JourneyFixture.route(); var u=user(r); var req=new UserLocationCheakinRequest(-6.1,-38.2); when(tripUserRepository.findTripNotStartedByLatitudeAndLongitude(r.getId(),req.latitude(),req.longitude(),u.getId())).thenReturn(Optional.empty()); assertThrows(TripUserNotFoundExeption.class,()->useCase.execute(r.getId(),u,req)); verify(tripUserRepository,never()).save(any()); verifyNoInteractions(auditEventRequestedEventSend); }
}
