package com.rota.facil.places.spring.events;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import com.rota.facil.places.fixture.PlacesFixture;
import com.rota.facil.places.persistence.repositories.*;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
@ExtendWith(MockitoExtension.class) class PrefectureDeactivatedPlacesEventListenerTest { @Mock InstitutionRepository institutions; @Mock BoardPointRepository points; @InjectMocks PrefectureDeactivatedPlacesEventListener listener;
@Test void deactivatesBoth(){ var id=UUID.randomUUID(); listener.execute(new PrefectureDeactivatedEvent(id)); verify(institutions).deactivateAllByPrefectureId(id); verify(points).deactivateAllByPrefectureId(id); }
@Test void failureStopsFlow(){ var id=UUID.randomUUID(); doThrow(new IllegalStateException("failure")).when(institutions).deactivateAllByPrefectureId(id); assertThrows(IllegalStateException.class,()->listener.execute(new PrefectureDeactivatedEvent(id))); verifyNoInteractions(points); }}