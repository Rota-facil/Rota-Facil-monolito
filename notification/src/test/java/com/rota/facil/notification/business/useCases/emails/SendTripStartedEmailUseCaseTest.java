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
class SendTripStartedEmailUseCaseTest {
    @Mock private EmailSender emailSender;
    @InjectMocks private SendTripStartedEmailUseCase useCase;
    @Test
    void shouldNotifyExpectedRecipients() {
        var event = NotificationFixture.started(true);
        useCase.execute(event);
        var student = event.students().getFirst();
        verify(emailSender).execute(student.email(), "A viagem foi iniciada", "trip-started", Map.of("name", student.name(), "tripName", event.tripName()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldHandleEmptyStudents() {
        var event = NotificationFixture.started(false);
        useCase.execute(event);
        verifyNoInteractions(emailSender);
    }
}
