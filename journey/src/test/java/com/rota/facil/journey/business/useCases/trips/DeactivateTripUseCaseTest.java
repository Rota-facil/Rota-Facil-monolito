package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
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
class DeactivateTripUseCaseTest {
 @Mock TripRepository repo;
 @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
 @InjectMocks DeactivateTripUseCase useCase;
 @Test void deactivatesNotStartedTrip() { var u=user(Role.ADMIN); var t=JourneyFixture.trip(); when(repo.findByIdAndPrefectureIdForUpdate(t.getId(),u.getPrefecture().getId())).thenReturn(Optional.of(t)); useCase.execute(t.getId(),u); assertFalse(t.isActive()); verify(repo).save(t); verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class)); }
 @Test void rejectsStartedTrip() { var u=user(Role.ADMIN); var t=JourneyFixture.trip(); t.setActualStatus(Progress.STARTED); when(repo.findByIdAndPrefectureIdForUpdate(t.getId(),u.getPrefecture().getId())).thenReturn(Optional.of(t)); assertThrows(DeactivateTripExceptions.class,()->useCase.execute(t.getId(),u)); assertTrue(t.isActive()); verify(repo,never()).save(any()); verifyNoInteractions(auditEventRequestedEventSend); }
 @Test void rejectsMissingTrip() { var u=user(Role.ADMIN); var id=UUID.randomUUID(); when(repo.findByIdAndPrefectureIdForUpdate(id,u.getPrefecture().getId())).thenReturn(Optional.empty()); assertThrows(TripNotFoundException.class,()->useCase.execute(id,u)); verify(repo,never()).save(any()); verifyNoInteractions(auditEventRequestedEventSend); }

}
