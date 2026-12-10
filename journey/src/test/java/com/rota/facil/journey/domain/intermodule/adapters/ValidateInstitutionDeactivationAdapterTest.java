package com.rota.facil.journey.domain.intermodule.adapters;

import com.rota.facil.journey.http.exceptions.InstitutionInActiveTripException;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.domain.intermodule.ports.journey.ValidateInstitutionDeactivationPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidateInstitutionDeactivationAdapterTest {
    @Mock
    private TripRepository tripRepository;
    @InjectMocks
    private ValidateInstitutionDeactivationAdapter adapter;

    @Test
    void shouldAllowDeactivationWithoutInProgressTrip() {
        UUID institutionId = UUID.randomUUID();
        when(tripRepository.existsInProgressTripByInstitutionId(institutionId)).thenReturn(false);
        ValidateInstitutionDeactivationPort port = adapter;

        assertDoesNotThrow(() -> port.execute(institutionId));

        verify(tripRepository).existsInProgressTripByInstitutionId(institutionId);
        verifyNoMoreInteractions(tripRepository);
    }

    @Test
    void shouldRejectDeactivationWithInProgressTrip() {
        UUID institutionId = UUID.randomUUID();
        when(tripRepository.existsInProgressTripByInstitutionId(institutionId)).thenReturn(true);
        ValidateInstitutionDeactivationPort port = adapter;

        assertThrows(InstitutionInActiveTripException.class, () -> port.execute(institutionId));

        verify(tripRepository).existsInProgressTripByInstitutionId(institutionId);
        verifyNoMoreInteractions(tripRepository);
    }
}
