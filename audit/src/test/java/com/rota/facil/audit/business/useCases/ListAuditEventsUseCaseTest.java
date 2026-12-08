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
import org.springframework.data.domain.*;
import com.rota.facil.users.domain.Role;

@ExtendWith(MockitoExtension.class)
class ListAuditEventsUseCaseTest {
    @Mock AuditEventRepository repository;
    @InjectMocks ListAuditEventsUseCase useCase;
    @Test void shouldListAllEventsForSuperuser() {
        var user = AuditFixture.user(Role.SUPERUSER, null);
        var pageable = PageRequest.of(1, 2);
        var entity = AuditFixture.entity(AuditFixture.data(true));
        when(repository.findAllByOrderByOccurredAtDesc(pageable)).thenReturn(new PageImpl<>(List.of(entity), pageable, 3));
        var result = useCase.execute(user, pageable);
        assertEquals(List.of(AuditEventResponse.from(entity)), result.getContent());
        assertEquals(3, result.getTotalElements());
        assertEquals(1, result.getNumber());
        verify(repository).findAllByOrderByOccurredAtDesc(pageable);
        verifyNoMoreInteractions(repository);
    }
    @Test void shouldRestrictAdminToOwnPrefecture() {
        var data = AuditFixture.data(true);
        var user = AuditFixture.user(Role.ADMIN, data.prefectureId());
        var pageable = PageRequest.of(0, 10);
        var entity = AuditFixture.entity(data);
        when(repository.findAllByPrefectureIdOrderByOccurredAtDesc(data.prefectureId(), pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        var result = useCase.execute(user, pageable);
        assertEquals(List.of(AuditEventResponse.from(entity)), result.getContent());
        verify(repository).findAllByPrefectureIdOrderByOccurredAtDesc(data.prefectureId(), pageable);
        verifyNoMoreInteractions(repository);
    }
    @Test void shouldReturnEmptyPage() {
        var pageable = PageRequest.of(0, 10);
        when(repository.findAllByOrderByOccurredAtDesc(pageable)).thenReturn(Page.empty(pageable));
        var result = useCase.execute(AuditFixture.user(Role.SUPERUSER, null), pageable);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        verify(repository).findAllByOrderByOccurredAtDesc(pageable);
    }
    @Test void shouldPropagateRepositoryFailure() {
        var pageable = PageRequest.of(0, 10);
        var failure = new IllegalStateException("Query failure");
        when(repository.findAllByOrderByOccurredAtDesc(pageable)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> useCase.execute(AuditFixture.user(Role.SUPERUSER, null), pageable)));
        verify(repository).findAllByOrderByOccurredAtDesc(pageable);
    }
}
