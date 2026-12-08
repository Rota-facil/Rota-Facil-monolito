package com.rota.facil.notification.listeners;
import com.rota.facil.messaging.events.internal.PrefectureApplicationEvaluatedEvent;
import com.rota.facil.notification.business.useCases.emails.SendPrefectureApplicationEvaluatedEmailUseCase;
import com.rota.facil.notification.fixture.NotificationFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class PrefectureApplicationEvaluatedEmailListenerTest {
    @Mock private SendPrefectureApplicationEvaluatedEmailUseCase sendPrefectureApplicationEvaluatedEmailUseCase;
    @InjectMocks private PrefectureApplicationEvaluatedEmailListener listener;
    @Test void shouldForwardEvent() {
        var event = NotificationFixture.prefecture("APPROVED");
        listener.execute(event);
        verify(sendPrefectureApplicationEvaluatedEmailUseCase).execute(event);
        verifyNoMoreInteractions(sendPrefectureApplicationEvaluatedEmailUseCase);
    }
}
