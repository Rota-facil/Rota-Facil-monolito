package com.rota.facil.notification.listeners;
import com.rota.facil.messaging.events.internal.TripStartedEvent;
import com.rota.facil.notification.business.useCases.emails.SendTripStartedEmailUseCase;
import com.rota.facil.notification.fixture.NotificationFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class TripStartedEmailListenerTest {
    @Mock private SendTripStartedEmailUseCase sendTripStartedEmailUseCase;
    @InjectMocks private TripStartedEmailListener listener;
    @Test void shouldForwardEvent() {
        var event = NotificationFixture.started(true);
        listener.execute(event);
        verify(sendTripStartedEmailUseCase).execute(event);
        verifyNoMoreInteractions(sendTripStartedEmailUseCase);
    }
}
