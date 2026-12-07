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
class SendTripFinishedEmailUseCaseTest {
    @Mock private EmailSender emailSender;
    @InjectMocks private SendTripFinishedEmailUseCase useCase;
    @Test
    void shouldNotifyExpectedRecipients() {
        var event = NotificationFixture.finished(true);
        useCase.execute(event);
        var student = event.students().getFirst();
        verify(emailSender).execute(student.email(), "Avalie sua viagem no Rota Fácil", "trip-finished-student", Map.of("name", student.name(), "tripName", event.tripName()));
        verify(emailSender).execute(event.driver().email(), "Avalie os alunos da viagem", "trip-finished-driver", Map.of("name", event.driver().name(), "tripName", event.tripName()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldHandleMissingDriver() {
        var event = NotificationFixture.finished(false);
        useCase.execute(event);
        var student = event.students().getFirst();
        verify(emailSender).execute(student.email(), "Avalie sua viagem no Rota Fácil", "trip-finished-student", Map.of("name", student.name(), "tripName", event.tripName()));
        verifyNoMoreInteractions(emailSender);
    }
}
