package com.rota.facil.notification.business.useCases.emails;
import com.rota.facil.notification.business.helpers.emails.EmailSender;
import com.rota.facil.notification.fixture.NotificationFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(MockitoExtension.class)
class SendAdminCreatedEmailUseCaseTest {
    @Mock private EmailSender emailSender;
    @InjectMocks private SendAdminCreatedEmailUseCase useCase;
    @Test
    void shouldSendExpectedEmail() {
        var event = NotificationFixture.admin();
        useCase.execute(event);
        verify(emailSender).execute(event.email(), "Acesso administrativo ao Rota Fácil", "admin-created", Map.of("name", event.name(), "email", event.email(), "password", event.password(), "prefectureName", event.prefectureName()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldPropagateSenderFailure() {
        var event = NotificationFixture.admin();
        doThrow(new IllegalStateException("failure")).when(emailSender).execute(anyString(), anyString(), anyString(), anyMap());
        assertThrows(IllegalStateException.class, () -> useCase.execute(event));
    }
}
