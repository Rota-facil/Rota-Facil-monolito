package com.rota.facil.notification.listeners;
import com.rota.facil.messaging.events.internal.TripFinishedEvent;
import com.rota.facil.notification.business.useCases.emails.SendTripFinishedEmailUseCase;
import com.rota.facil.notification.fixture.NotificationFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class TripFinishedEmailListenerTest {
    @Mock private SendTripFinishedEmailUseCase sendTripFinishedEmailUseCase;
    @InjectMocks private TripFinishedEmailListener listener;
    @Test void shouldForwardEvent() {
        var event = NotificationFixture.finished(true);
        listener.execute(event);
        verify(sendTripFinishedEmailUseCase).execute(event);
        verifyNoMoreInteractions(sendTripFinishedEmailUseCase);
    }
}
