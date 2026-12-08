package com.rota.facil.notification.listeners;
import com.rota.facil.messaging.events.internal.DriverCreatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendDriverCreatedEmailUseCase;
import com.rota.facil.notification.fixture.NotificationFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class DriverCreatedEmailListenerTest {
    @Mock private SendDriverCreatedEmailUseCase sendDriverCreatedEmailUseCase;
    @InjectMocks private DriverCreatedEmailListener listener;
    @Test void shouldForwardEvent() {
        var event = NotificationFixture.driver();
        listener.execute(event);
        verify(sendDriverCreatedEmailUseCase).execute(event);
        verifyNoMoreInteractions(sendDriverCreatedEmailUseCase);
    }
}
