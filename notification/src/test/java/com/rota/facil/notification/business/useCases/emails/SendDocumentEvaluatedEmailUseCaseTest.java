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
class SendDocumentEvaluatedEmailUseCaseTest {
    @Mock private EmailSender emailSender;
    @InjectMocks private SendDocumentEvaluatedEmailUseCase useCase;
    @Test
    void shouldSendApprovedEmail() {
        var event = NotificationFixture.document("APPROVED");
        useCase.execute(event);
        verify(emailSender).execute(event.email(), "Seu documento foi aprovado no Rota Fácil", "document-evaluated", Map.of("name", event.name(), "documentType", event.documentType(), "status", event.status()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldSendRejectedEmail() {
        var event = NotificationFixture.document("REJECTED");
        useCase.execute(event);
        verify(emailSender).execute(event.email(), "Seu documento precisa ser reenviado no Rota Fácil", "document-evaluated", Map.of("name", event.name(), "documentType", event.documentType(), "status", event.status()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldSendPendingEmail() {
        var event = NotificationFixture.document("PENDING");
        useCase.execute(event);
        verify(emailSender).execute(event.email(), "Atualização da análise do seu documento no Rota Fácil", "document-evaluated", Map.of("name", event.name(), "documentType", event.documentType(), "status", event.status()));
        verifyNoMoreInteractions(emailSender);
    }
}
