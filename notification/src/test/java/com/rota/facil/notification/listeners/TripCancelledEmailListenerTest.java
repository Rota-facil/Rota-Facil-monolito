package com.rota.facil.notification.listeners;
import com.rota.facil.messaging.events.internal.TripCancelledEvent;
import com.rota.facil.notification.business.useCases.emails.SendTripCancelledEmailUseCase;
import com.rota.facil.notification.fixture.NotificationFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class TripCancelledEmailListenerTest {
    @Mock private SendTripCancelledEmailUseCase sendTripCancelledEmailUseCase;
    @InjectMocks private TripCancelledEmailListener listener;
    @Test void shouldForwardEvent() {
        var event = NotificationFixture.cancelled(true);
        listener.execute(event);
        verify(sendTripCancelledEmailUseCase).execute(event);
        verifyNoMoreInteractions(sendTripCancelledEmailUseCase);
    }
}
