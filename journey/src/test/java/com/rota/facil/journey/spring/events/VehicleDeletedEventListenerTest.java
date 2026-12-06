package com.rota.facil.journey.spring.events;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.journey.persistence.repositories.RouteRecurringRepository;
import com.rota.facil.messaging.events.internal.VehicleDeletedEvent;

@ExtendWith(MockitoExtension.class)
class VehicleDeletedEventListenerTest {
    @Mock RouteRecurringRepository repository;
    
    @InjectMocks VehicleDeletedEventListener listener;
    @Test void shouldProcessEvent() {
        UUID id = UUID.randomUUID();
        listener.execute(new VehicleDeletedEvent(id));
        verify(repository).deleteAllByVehicleId(id);
        
    }
    @Test void shouldPropagateRepositoryFailure() {
        UUID id = UUID.randomUUID();
        RuntimeException failure = new IllegalStateException("Falha no repositorio");
        doThrow(failure).when(repository).deleteAllByVehicleId(id);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> listener.execute(new VehicleDeletedEvent(id))));
        verify(repository).deleteAllByVehicleId(id);
        
    }
}
