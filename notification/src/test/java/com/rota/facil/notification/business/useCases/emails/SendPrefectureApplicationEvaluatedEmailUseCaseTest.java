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
class SendPrefectureApplicationEvaluatedEmailUseCaseTest {
    @Mock private EmailSender emailSender;
    @InjectMocks private SendPrefectureApplicationEvaluatedEmailUseCase useCase;
    @Test
    void shouldSendApprovedEmail() {
        var event = NotificationFixture.prefecture("APPROVED");
        useCase.execute(event);
        verify(emailSender).execute(event.responsibleEmail(), "Sua prefeitura foi aprovada no Rota Fácil", "prefecture-approved", Map.of("name", event.responsibleName(), "prefectureName", event.prefectureName(), "status", event.status(), "rejectionReason", event.rejectionReason(), "trackingUrl", event.trackingUrl()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldSendRejectedEmail() {
        var event = NotificationFixture.prefecture("REJECTED");
        useCase.execute(event);
        verify(emailSender).execute(event.responsibleEmail(), "Atualização da candidatura da sua prefeitura", "prefecture-rejected", Map.of("name", event.responsibleName(), "prefectureName", event.prefectureName(), "status", event.status(), "rejectionReason", event.rejectionReason(), "trackingUrl", event.trackingUrl()));
        verifyNoMoreInteractions(emailSender);
    }
    @Test
    void shouldSendPendingEmail() {
        var event = NotificationFixture.prefecture("PENDING");
        useCase.execute(event);
        verify(emailSender).execute(event.responsibleEmail(), "Sua candidatura está em análise no Rota Fácil", "prefecture-analysis", Map.of("name", event.responsibleName(), "prefectureName", event.prefectureName(), "status", event.status(), "rejectionReason", event.rejectionReason(), "trackingUrl", event.trackingUrl()));
        verifyNoMoreInteractions(emailSender);
    }
}
