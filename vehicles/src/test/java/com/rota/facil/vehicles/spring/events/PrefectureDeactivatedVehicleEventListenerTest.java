package com.rota.facil.vehicles.spring.events;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static com.rota.facil.vehicles.fixture.VehicleFixture.*;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
@ExtendWith(MockitoExtension.class)
class PrefectureDeactivatedVehicleEventListenerTest {
 @Mock VehicleRepository repository;
 @InjectMocks PrefectureDeactivatedVehicleEventListener listener;
 @Test void deactivatesOnlyRequestedPrefecture() {
 listener.execute(new PrefectureDeactivatedEvent(PREFECTURE_ID));
 verify(repository).deactivateAllByPrefectureId(PREFECTURE_ID);
 verifyNoMoreInteractions(repository);
 }
 @Test void propagatesRepositoryFailure() {
 doThrow(new IllegalStateException("failure")).when(repository).deactivateAllByPrefectureId(PREFECTURE_ID);
 assertThrows(IllegalStateException.class,()->listener.execute(new PrefectureDeactivatedEvent(PREFECTURE_ID)));
 verify(repository).deactivateAllByPrefectureId(PREFECTURE_ID);
 }
}
