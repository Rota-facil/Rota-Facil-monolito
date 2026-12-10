package com.rota.facil.journey.domain.intermodule.adapters;

import com.rota.facil.journey.http.exceptions.BoardPointInActiveTripException;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.domain.intermodule.ports.journey.ValidateBoardPointDeactivationPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidateBoardPointDeactivationAdapterTest {
    @Mock
    private TripRepository tripRepository;
    @InjectMocks
    private ValidateBoardPointDeactivationAdapter adapter;

    @Test
    void shouldAllowDeactivationWithoutInProgressTrip() {
        UUID boardPointId = UUID.randomUUID();
        when(tripRepository.existsInProgressTripByBoardPointId(boardPointId)).thenReturn(false);
        ValidateBoardPointDeactivationPort port = adapter;

        assertDoesNotThrow(() -> port.execute(boardPointId));

        verify(tripRepository).existsInProgressTripByBoardPointId(boardPointId);
        verifyNoMoreInteractions(tripRepository);
    }

    @Test
    void shouldRejectDeactivationWithInProgressTrip() {
        UUID boardPointId = UUID.randomUUID();
        when(tripRepository.existsInProgressTripByBoardPointId(boardPointId)).thenReturn(true);
        ValidateBoardPointDeactivationPort port = adapter;

        assertThrows(BoardPointInActiveTripException.class, () -> port.execute(boardPointId));

        verify(tripRepository).existsInProgressTripByBoardPointId(boardPointId);
        verifyNoMoreInteractions(tripRepository);
    }
}
