package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.TripCancelledEventSend;
import com.rota.facil.messaging.send.TripCancelledNotificationEventSend;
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
class CancelTripUseCaseTest {
 @Mock TripRepository repo;
 @Mock TripMapper mapper;
 @Mock TripNotificationEventFactory factory;
 @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@Mock private TripCancelledEventSend tripCancelledEventSend;
@Mock private TripCancelledNotificationEventSend tripCancelledNotificationEventSend;
 @InjectMocks CancelTripUseCase useCase;
 @Test void cancelsTripAndPublishesEvents() { var u=user(Role.DRIVER); u.moveToOnRoute(); var t=JourneyFixture.trip(); t.setActualStatus(Progress.STARTED); t.setVehicle(VehicleEntity.builder().build()); var request=new CancelTripRequest("Manutencao"); var event=new TripCancelledEvent(t.getId(),t.getName(),request.reasonOfCancellation(),List.of(),null); when(repo.findTripByIdAndPrefectureIdAndDriverId(t.getId(),u.getPrefecture().getId(),u.getId())).thenReturn(Optional.of(t)); when(repo.save(t)).thenReturn(t); when(factory.cancelled(t)).thenReturn(event); var notification = new TripCancelledNotificationEvent(t.getId(), u.getPrefecture().getId(), t.getName(), request.reasonOfCancellation(), null, List.of()); when(factory.cancelledNotification(t)).thenReturn(notification); when(mapper.map(t)).thenAnswer(i->response(t)); var result=useCase.execute(u,t.getId(),request); assertEquals(t.getId(),result.id()); assertEquals(request.reasonOfCancellation(),result.reasonOfCancellation()); assertEquals(Progress.CANCELLED,t.getActualStatus()); assertEquals(Progress.CANCELLED,t.getTripStatus().getFirst().getProgress()); assertEquals(VehicleStatus.OUT_OF_OPERATION,t.getVehicle().getStatus()); assertEquals(UserStatus.AVAILABLE,u.getStatus()); verify(repo).save(t); verify(tripCancelledEventSend).execute(event); verify(tripCancelledNotificationEventSend).execute(notification); verify(factory).cancelledNotification(t); var audit=ArgumentCaptor.forClass(AuditEventRequestedEvent.class); verify(auditEventRequestedEventSend).execute(audit.capture()); assertEquals("STARTED",audit.getValue().beforeData().get("status")); assertEquals("CANCELLED",audit.getValue().afterData().get("status")); assertEquals("Manutencao",audit.getValue().afterData().get("reasonOfCancellation")); assertTrue(audit.getValue().description().contains(t.getName())); assertTrue(audit.getValue().description().contains(u.getName())); assertTrue(audit.getValue().description().contains("Motivo: Manutencao")); }
 @Test void rejectsAlreadyCancelledTrip() { var u=user(Role.DRIVER); var t=JourneyFixture.trip(); t.setActualStatus(Progress.CANCELLED); when(repo.findTripByIdAndPrefectureIdAndDriverId(t.getId(),u.getPrefecture().getId(),u.getId())).thenReturn(Optional.of(t)); assertThrows(TripAlreadyCancelledException.class,()->useCase.execute(u,t.getId(),new CancelTripRequest("Motivo"))); verify(repo,never()).save(any()); verifyNoInteractions(mapper,factory,auditEventRequestedEventSend, tripCancelledEventSend, tripCancelledNotificationEventSend); }
 @Test void rejectsMissingTrip() { var u=user(Role.DRIVER); var id=UUID.randomUUID(); when(repo.findTripByIdAndPrefectureIdAndDriverId(id,u.getPrefecture().getId(),u.getId())).thenReturn(Optional.empty()); assertThrows(TripNotFoundException.class,()->useCase.execute(u,id,new CancelTripRequest("Motivo"))); verify(repo,never()).save(any()); verifyNoInteractions(mapper,factory,auditEventRequestedEventSend, tripCancelledEventSend, tripCancelledNotificationEventSend); }

}
