package com.rota.facil.journey.spring.events;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
import com.rota.facil.journey.persistence.repositories.TripRepository;

@ExtendWith(MockitoExtension.class)
class PrefectureDeactivatedJourneyEventListenerTest {
    @Mock RouteRepository repository;
    @Mock TripRepository tripRepository;
    @InjectMocks PrefectureDeactivatedJourneyEventListener listener;
    @Test void shouldProcessEvent() {
        UUID id = UUID.randomUUID();
        listener.execute(new PrefectureDeactivatedEvent(id));
        verify(repository).deactivateAllByPrefectureId(id);
        verify(tripRepository).cancelAllPendingByPrefectureId(id, "Viagem cancelada devido à desativação da prefeitura");
    }
    @Test void shouldPropagateRepositoryFailure() {
        UUID id = UUID.randomUUID();
        RuntimeException failure = new IllegalStateException("Falha no repositorio");
        doThrow(failure).when(repository).deactivateAllByPrefectureId(id);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> listener.execute(new PrefectureDeactivatedEvent(id))));
        verify(repository).deactivateAllByPrefectureId(id);
        verifyNoInteractions(tripRepository);
    }
}
