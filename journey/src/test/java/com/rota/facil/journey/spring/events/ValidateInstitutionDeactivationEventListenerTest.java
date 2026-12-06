package com.rota.facil.journey.spring.events;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.messaging.events.internal.ValidateInstitutionDeactivationEvent;
import com.rota.facil.journey.http.exceptions.InstitutionInActiveTripException;

@ExtendWith(MockitoExtension.class)
class ValidateInstitutionDeactivationEventListenerTest {
    @Mock TripRepository tripRepository;
    @InjectMocks ValidateInstitutionDeactivationEventListener listener;
    @Test void shouldAllowDeactivationWithoutActiveTrip() {
        UUID id = UUID.randomUUID();
        when(tripRepository.existsInProgressTripByInstitutionId(id)).thenReturn(false);
        assertDoesNotThrow(() -> listener.execute(new ValidateInstitutionDeactivationEvent(id)));
        verify(tripRepository).existsInProgressTripByInstitutionId(id);
    }
    @Test void shouldRejectDeactivationWithActiveTrip() {
        UUID id = UUID.randomUUID();
        when(tripRepository.existsInProgressTripByInstitutionId(id)).thenReturn(true);
        assertThrows(InstitutionInActiveTripException.class, () -> listener.execute(new ValidateInstitutionDeactivationEvent(id)));
        verify(tripRepository).existsInProgressTripByInstitutionId(id);
    }
}
