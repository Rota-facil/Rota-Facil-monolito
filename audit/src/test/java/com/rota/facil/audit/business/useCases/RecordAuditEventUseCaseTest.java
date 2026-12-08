package com.rota.facil.audit.business.useCases;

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

@ExtendWith(MockitoExtension.class)
class RecordAuditEventUseCaseTest {
    @Mock AuditEventRepository repository;
    @InjectMocks RecordAuditEventUseCase useCase;

    @Test void shouldPersistSuccessfulEvent() { assertPersisted(true); }
    @Test void shouldPersistUnsuccessfulEvent() { assertPersisted(false); }
    private void assertPersisted(boolean successful) {
        var data = AuditFixture.data(successful);
        var before = LocalDateTime.now();
        useCase.execute(data);
        var after = LocalDateTime.now();
        var captor = ArgumentCaptor.forClass(AuditEventEntity.class);
        verify(repository).save(captor.capture());
        var entity = captor.getValue();
        assertFalse(entity.getOccurredAt().isBefore(before));
        assertFalse(entity.getOccurredAt().isAfter(after));
        assertEquals(data.action(), entity.getAction());
        assertEquals(data.resourceType(), entity.getResourceType());
        assertEquals(data.resourceId(), entity.getResourceId());
        assertEquals(data.actorId(), entity.getActorId());
        assertEquals(data.actorName(), entity.getActorName());
        assertEquals(data.actorEmail(), entity.getActorEmail());
        assertEquals(data.actorRole(), entity.getActorRole());
        assertEquals(data.prefectureId(), entity.getPrefectureId());
        assertEquals(data.successful(), entity.isSuccessful());
        assertEquals(data.description(), entity.getDescription());
        assertEquals(data.beforeData(), entity.getBeforeData());
        assertEquals(data.afterData(), entity.getAfterData());
        assertEquals(data.changedFields(), entity.getChangedFields());
        verifyNoMoreInteractions(repository);
    }
    @Test void shouldPropagateRepositoryFailure() {
        var failure = new IllegalStateException("Persistence failure");
        when(repository.save(any(AuditEventEntity.class))).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> useCase.execute(AuditFixture.data(true))));
        verify(repository).save(any(AuditEventEntity.class));
    }
}
