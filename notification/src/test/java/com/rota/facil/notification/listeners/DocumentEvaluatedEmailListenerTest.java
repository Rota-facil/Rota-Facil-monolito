package com.rota.facil.notification.listeners;
import com.rota.facil.messaging.events.internal.DocumentEvaluatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendDocumentEvaluatedEmailUseCase;
import com.rota.facil.notification.fixture.NotificationFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class DocumentEvaluatedEmailListenerTest {
    @Mock private SendDocumentEvaluatedEmailUseCase sendDocumentEvaluatedEmailUseCase;
    @InjectMocks private DocumentEvaluatedEmailListener listener;
    @Test void shouldForwardEvent() {
        var event = NotificationFixture.document("APPROVED");
        listener.execute(event);
        verify(sendDocumentEvaluatedEmailUseCase).execute(event);
        verifyNoMoreInteractions(sendDocumentEvaluatedEmailUseCase);
    }
}
