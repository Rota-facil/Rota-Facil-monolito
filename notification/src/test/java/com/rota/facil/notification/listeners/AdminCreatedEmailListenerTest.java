package com.rota.facil.notification.listeners;
import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import com.rota.facil.notification.business.useCases.emails.SendAdminCreatedEmailUseCase;
import com.rota.facil.notification.fixture.NotificationFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class AdminCreatedEmailListenerTest {
    @Mock private SendAdminCreatedEmailUseCase sendAdminCreatedEmailUseCase;
    @InjectMocks private AdminCreatedEmailListener listener;
    @Test void shouldForwardEvent() {
        var event = NotificationFixture.admin();
        listener.execute(event);
        verify(sendAdminCreatedEmailUseCase).execute(event);
        verifyNoMoreInteractions(sendAdminCreatedEmailUseCase);
    }
}
