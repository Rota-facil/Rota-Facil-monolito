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
import com.rota.facil.messaging.events.internal.ValidateBoardPointDeactivationEvent;
import com.rota.facil.journey.http.exceptions.BoardPointInActiveTripException;

@ExtendWith(MockitoExtension.class)
class ValidateBoardPointDeactivationEventListenerTest {
    @Mock TripRepository tripRepository;
    @InjectMocks ValidateBoardPointDeactivationEventListener listener;
    @Test void shouldAllowDeactivationWithoutActiveTrip() {
        UUID id = UUID.randomUUID();
        when(tripRepository.existsInProgressTripByBoardPointId(id)).thenReturn(false);
        assertDoesNotThrow(() -> listener.execute(new ValidateBoardPointDeactivationEvent(id)));
        verify(tripRepository).existsInProgressTripByBoardPointId(id);
    }
    @Test void shouldRejectDeactivationWithActiveTrip() {
        UUID id = UUID.randomUUID();
        when(tripRepository.existsInProgressTripByBoardPointId(id)).thenReturn(true);
        assertThrows(BoardPointInActiveTripException.class, () -> listener.execute(new ValidateBoardPointDeactivationEvent(id)));
        verify(tripRepository).existsInProgressTripByBoardPointId(id);
    }
}
