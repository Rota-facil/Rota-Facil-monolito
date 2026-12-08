package com.rota.facil.notification.listeners;
import com.rota.facil.messaging.events.internal.UserCreatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendAccountCreatedEmailUseCase;
import com.rota.facil.notification.fixture.NotificationFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class UserCreatedEmailListenerTest {
    @Mock private SendAccountCreatedEmailUseCase sendAccountCreatedEmailUseCase;
    @InjectMocks private UserCreatedEmailListener listener;
    @Test void shouldForwardEvent() {
        var event = NotificationFixture.account();
        listener.execute(event);
        verify(sendAccountCreatedEmailUseCase).execute(event);
        verifyNoMoreInteractions(sendAccountCreatedEmailUseCase);
    }
}
