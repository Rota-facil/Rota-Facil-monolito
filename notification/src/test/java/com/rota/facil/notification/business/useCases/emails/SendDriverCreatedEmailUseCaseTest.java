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
class SendDriverCreatedEmailUseCaseTest {
    @Mock private EmailSender emailSender;
    @InjectMocks private SendDriverCreatedEmailUseCase useCase;
    @Test
    void shouldSendExpectedEmail() {
        var event = NotificationFixture.driver();
        useCase.execute(event);
        verify(emailSender).execute(event.email(), "Sua conta de motorista Rota Fácil foi criada", "driver-created", Map.of("name", event.name(), "email", event.email(), "password", event.password(), "prefectureName", event.prefectureName()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldPropagateSenderFailure() {
        var event = NotificationFixture.driver();
        doThrow(new IllegalStateException("failure")).when(emailSender).execute(anyString(), anyString(), anyString(), anyMap());
        assertThrows(IllegalStateException.class, () -> useCase.execute(event));
    }
}
