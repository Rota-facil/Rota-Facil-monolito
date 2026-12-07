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
class SendTripCancelledEmailUseCaseTest {
    @Mock private EmailSender emailSender;
    @InjectMocks private SendTripCancelledEmailUseCase useCase;
    @Test
    void shouldNotifyExpectedRecipients() {
        var event = NotificationFixture.cancelled(true);
        useCase.execute(event);
        var student = event.students().getFirst();
        verify(emailSender).execute(student.email(), "A viagem foi cancelada", "trip-cancelled", Map.of("name", student.name(), "tripName", event.tripName(), "cancellationReason", event.cancellationReason()));
        verify(emailSender).execute(event.driver().email(), "A viagem foi cancelada", "trip-cancelled", Map.of("name", event.driver().name(), "tripName", event.tripName(), "cancellationReason", event.cancellationReason()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldHandleMissingDriver() {
        var event = NotificationFixture.cancelled(false);
        useCase.execute(event);
        var student = event.students().getFirst();
        verify(emailSender).execute(student.email(), "A viagem foi cancelada", "trip-cancelled", Map.of("name", student.name(), "tripName", event.tripName(), "cancellationReason", event.cancellationReason()));
        verifyNoMoreInteractions(emailSender);
    }
}
