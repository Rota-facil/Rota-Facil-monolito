package com.rota.facil.audit.http.controllers;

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
import org.springframework.http.HttpStatus;
import com.rota.facil.users.domain.Role;

@ExtendWith(MockitoExtension.class)
class AuditControllerTest {
    @Mock ListAuditEventsUseCase useCase;
    @InjectMocks AuditController controller;
    @Test void shouldReturnPageWithOkStatus() {
        var user = AuditFixture.user(Role.SUPERUSER, null);
        var pageable = PageRequest.of(0, 10);
        var page = new PageImpl<>(List.of(AuditEventResponse.from(AuditFixture.entity(AuditFixture.data(true)))));
        when(useCase.execute(user, pageable)).thenReturn(page);
        var response = controller.list(user, pageable);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(page, response.getBody());
        verify(useCase).execute(user, pageable);
    }
    @Test void shouldPropagateUseCaseFailure() {
        var user = AuditFixture.user(Role.SUPERUSER, null);
        var pageable = PageRequest.of(0, 10);
        var failure = new IllegalStateException("Query failure");
        when(useCase.execute(user, pageable)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> controller.list(user, pageable)));
        verify(useCase).execute(user, pageable);
    }
}
