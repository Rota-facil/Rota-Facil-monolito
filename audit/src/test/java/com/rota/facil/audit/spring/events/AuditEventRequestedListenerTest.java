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
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;

@ExtendWith(MockitoExtension.class)
class AuditEventRequestedListenerTest {
    @Mock RecordAuditEventUseCase useCase;
    @InjectMocks AuditEventRequestedListener listener;
    @Test void shouldForwardEventData() {
        var data = AuditFixture.data(false);
        var event = new AuditEventRequestedEvent(data.action().name(), data.resourceType().name(), data.resourceId(), data.actorId(), data.actorName(), data.actorEmail(), data.actorRole(), data.prefectureId(), data.successful(), data.description(), data.beforeData(), data.afterData(), data.changedFields());
        verifyNoInteractions(useCase);
        listener.execute(event);
        verify(useCase).execute(data);
        verifyNoMoreInteractions(useCase);
    }
    @Test void shouldPropagateRecordingFailure() {
        var data = AuditFixture.data(true);
        var event = new AuditEventRequestedEvent(data.action().name(), data.resourceType().name(), data.resourceId(), data.actorId(), data.actorName(), data.actorEmail(), data.actorRole(), data.prefectureId(), data.successful(), data.description(), data.beforeData(), data.afterData(), data.changedFields());
        var failure = new IllegalStateException("Recording failure");
        doThrow(failure).when(useCase).execute(any(RegisterAuditEventData.class));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> listener.execute(event)));
        verify(useCase).execute(data);
    }
    @Test void shouldRejectInvalidAction() {
        var data = AuditFixture.data(true);
        var event = new AuditEventRequestedEvent("INVALID", data.resourceType().name(), data.resourceId(), data.actorId(), data.actorName(), data.actorEmail(), data.actorRole(), data.prefectureId(), data.successful(), data.description(), data.beforeData(), data.afterData(), data.changedFields());
        assertThrows(IllegalArgumentException.class, () -> listener.execute(event));
        verifyNoInteractions(useCase);
    }
    @Test void shouldRejectInvalidResourceType() {
        var data = AuditFixture.data(true);
        var event = new AuditEventRequestedEvent(data.action().name(), "INVALID", data.resourceId(), data.actorId(), data.actorName(), data.actorEmail(), data.actorRole(), data.prefectureId(), data.successful(), data.description(), data.beforeData(), data.afterData(), data.changedFields());
        assertThrows(IllegalArgumentException.class, () -> listener.execute(event));
        verifyNoInteractions(useCase);
    }
}
