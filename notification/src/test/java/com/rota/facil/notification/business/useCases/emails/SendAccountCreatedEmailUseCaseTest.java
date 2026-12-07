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
class SendAccountCreatedEmailUseCaseTest {
    @Mock private EmailSender emailSender;
    @InjectMocks private SendAccountCreatedEmailUseCase useCase;
    @Test
    void shouldSendExpectedEmail() {
        var event = NotificationFixture.account();
        useCase.execute(event);
        verify(emailSender).execute(event.email(), "Sua conta Rota Fácil foi criada", "account-created", Map.of("name", event.name(), "prefectureName", event.prefectureName()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldPropagateSenderFailure() {
        var event = NotificationFixture.account();
        doThrow(new IllegalStateException("failure")).when(emailSender).execute(anyString(), anyString(), anyString(), anyMap());
        assertThrows(IllegalStateException.class, () -> useCase.execute(event));
    }
}
