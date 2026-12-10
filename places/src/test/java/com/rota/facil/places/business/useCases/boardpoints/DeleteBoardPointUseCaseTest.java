package com.rota.facil.places.business.useCases.boardpoints;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;

import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.places.business.helpers.boardpoints.FindBoardPointByIdHelper;
import com.rota.facil.places.domain.intermodule.ports.journey.ValidateBoardPointDeactivationPort;
import com.rota.facil.places.fixture.PlacesFixture;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import com.rota.facil.users.domain.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteBoardPointUseCaseTest {
    @Mock
    private BoardPointRepository repository;
    @Mock
    private FindBoardPointByIdHelper findBoardPointByIdHelper;
    @Mock
    private ValidateBoardPointDeactivationPort validationPort;
    @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
    @InjectMocks
    private DeleteBoardPointUseCase useCase;

    @Test
    void shouldValidateBeforeDeactivatingAndPublishOnlyAuditAfterSaving() {
        UUID prefectureId = UUID.randomUUID();
        var user = PlacesFixture.user(prefectureId);
        user.setRole(Role.ADMIN);
        user.setName("Admin teste");
        user.setEmail("admin@example.test");
        var entity = PlacesFixture.boardPoint(prefectureId);
        UUID id = entity.getId();
        when(findBoardPointByIdHelper.execute(id, prefectureId)).thenReturn(entity);
        doAnswer(invocation -> {
            assertTrue(entity.getActive(), "O recurso deve continuar ativo durante a validação");
            return null;
        }).when(validationPort).execute(id);

        useCase.execute(id, user);

        assertFalse(entity.getActive());
        var audit = ArgumentCaptor.forClass(AuditEventRequestedEvent.class);
        var order = inOrder(findBoardPointByIdHelper, validationPort, repository, auditEventRequestedEventSend);
        order.verify(findBoardPointByIdHelper).execute(id, prefectureId);
        order.verify(validationPort).execute(id);
        order.verify(repository).save(entity);
        order.verify(auditEventRequestedEventSend).execute(audit.capture());
        verifyNoMoreInteractions(validationPort, repository, auditEventRequestedEventSend);

        assertEquals("DELETE", audit.getValue().action());
        assertEquals("BOARD_POINT", audit.getValue().resourceType());
        assertEquals(id, audit.getValue().resourceId());
        assertEquals(user.getId(), audit.getValue().actorId());
        assertEquals(prefectureId, audit.getValue().prefectureId());
        assertTrue(audit.getValue().successful());
        assertEquals(Map.of("active", true), audit.getValue().beforeData());
        assertEquals(Map.of("active", false), audit.getValue().afterData());
        assertEquals(List.of("active"), audit.getValue().changedFields());
    }

    @Test
    void shouldPreserveActiveResourceAndSkipSaveAndAuditWhenValidationRejects() {
        UUID prefectureId = UUID.randomUUID();
        var user = PlacesFixture.user(prefectureId);
        var entity = PlacesFixture.boardPoint(prefectureId);
        UUID id = entity.getId();
        var rejection = new IllegalStateException("Recurso em viagem em andamento");
        when(findBoardPointByIdHelper.execute(id, prefectureId)).thenReturn(entity);
        doThrow(rejection).when(validationPort).execute(id);

        var thrown = assertThrows(IllegalStateException.class, () -> useCase.execute(id, user));

        assertSame(rejection, thrown);
        assertTrue(entity.getActive());
        verify(validationPort).execute(id);
        verifyNoInteractions(repository, auditEventRequestedEventSend);
    }

    @Test
    void shouldSkipValidationAndWritesWhenScopedLookupFails() {
        UUID prefectureId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        var user = PlacesFixture.user(prefectureId);
        var notFound = new IllegalArgumentException("Recurso não encontrado nesta prefeitura");
        when(findBoardPointByIdHelper.execute(id, prefectureId)).thenThrow(notFound);

        var thrown = assertThrows(IllegalArgumentException.class, () -> useCase.execute(id, user));

        assertSame(notFound, thrown);
        verifyNoInteractions(validationPort, repository, auditEventRequestedEventSend);
    }
}
