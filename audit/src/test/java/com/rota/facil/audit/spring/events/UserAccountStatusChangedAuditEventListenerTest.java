package com.rota.facil.audit.spring.events;

import com.rota.facil.audit.domain.*;
import com.rota.facil.audit.persistence.entities.AuditEventEntity;
import com.rota.facil.audit.http.dto.response.AuditEventResponse;
import com.rota.facil.audit.fixture.AuditFixture;
import java.util.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import com.rota.facil.audit.business.useCases.*;
import com.rota.facil.audit.persistence.repositories.AuditEventRepository;
import com.rota.facil.messaging.events.internal.UserAccountStatusChangedEvent;

@ExtendWith(MockitoExtension.class)
class UserAccountStatusChangedAuditEventListenerTest {
    @Mock RecordAuditEventUseCase useCase;
    @InjectMocks UserAccountStatusChangedAuditEventListener listener;
    @Test void shouldForwardEventData() {
        var data = AuditFixture.data(false);
        var event = new UserAccountStatusChangedEvent(data.resourceId(), data.actorId(), data.actorName(), data.actorEmail(), data.actorRole(), data.prefectureId(), data.successful(), data.description(), data.beforeData(), data.afterData(), data.changedFields());
        verifyNoInteractions(useCase);
        listener.execute(event);
        verify(useCase).execute(new RegisterAuditEventData(AuditAction.USER_ACCOUNT_STATUS_CHANGED, AuditResourceType.USER, data.resourceId(), data.actorId(), data.actorName(), data.actorEmail(), data.actorRole(), data.prefectureId(), data.successful(), data.description(), data.beforeData(), data.afterData(), data.changedFields()));
        verifyNoMoreInteractions(useCase);
    }
    @Test void shouldPropagateRecordingFailure() {
        var data = AuditFixture.data(true);
        var event = new UserAccountStatusChangedEvent(data.resourceId(), data.actorId(), data.actorName(), data.actorEmail(), data.actorRole(), data.prefectureId(), data.successful(), data.description(), data.beforeData(), data.afterData(), data.changedFields());
        var failure = new IllegalStateException("Recording failure");
        doThrow(failure).when(useCase).execute(any(RegisterAuditEventData.class));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> listener.execute(event)));
        verify(useCase).execute(new RegisterAuditEventData(AuditAction.USER_ACCOUNT_STATUS_CHANGED, AuditResourceType.USER, data.resourceId(), data.actorId(), data.actorName(), data.actorEmail(), data.actorRole(), data.prefectureId(), data.successful(), data.description(), data.beforeData(), data.afterData(), data.changedFields()));
    }
}
