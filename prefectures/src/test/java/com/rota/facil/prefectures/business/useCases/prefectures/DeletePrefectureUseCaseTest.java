package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.PrefectureDeactivatedEventSend;

import com.rota.facil.prefectures.business.helpers.*;
import com.rota.facil.prefectures.domain.*;
import com.rota.facil.prefectures.domain.enums.*;
import com.rota.facil.prefectures.domain.intermodule.ports.files.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.*;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.*;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.*;
import com.rota.facil.prefectures.http.exceptions.*;
import com.rota.facil.prefectures.persistence.entitites.*;
import com.rota.facil.prefectures.persistence.mappers.*;
import com.rota.facil.prefectures.persistence.repositories.*;
import com.rota.facil.prefectures.spring.events.mappers.*;
import com.rota.facil.messaging.events.internal.*;
import com.rota.facil.prefectures.fixture.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeletePrefectureUseCaseTest {
 private final com.rota.facil.messaging.audit.AuditActor actor = new com.rota.facil.messaging.audit.AuditActor(UUID.randomUUID(), "Gestor teste", "gestor@example.test", "SUPERUSER");
 @Mock PrefectureRepository repository;
 @Mock FetchPrefectureByIdHelper helper;
 @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@Mock private PrefectureDeactivatedEventSend prefectureDeactivatedEventSend;
 @InjectMocks DeletePrefectureUseCase useCase;
 @Test void deactivatesAndPublishesEvents(){var e=PrefectureFixture.prefecture();when(helper.execute(e.getId())).thenReturn(e);useCase.execute(e.getId(),actor);assertFalse(e.getActive());var audit=ArgumentCaptor.forClass(AuditEventRequestedEvent.class);var order=inOrder(repository,auditEventRequestedEventSend, prefectureDeactivatedEventSend);order.verify(repository).save(e);order.verify(prefectureDeactivatedEventSend).execute(new PrefectureDeactivatedEvent(e.getId()));order.verify(auditEventRequestedEventSend).execute(audit.capture());assertEquals("DELETE",audit.getValue().action());assertEquals(actor.id(),audit.getValue().actorId());assertEquals(actor.name(),audit.getValue().actorName());assertEquals(e.getId(),audit.getValue().prefectureId());assertTrue(audit.getValue().description().contains(e.getName()));assertTrue(audit.getValue().description().contains(actor.name()));assertEquals(e.getId(),audit.getValue().resourceId());assertEquals(false,audit.getValue().afterData().get("active"));assertEquals(true,audit.getValue().beforeData().get("active"));}
 @Test void doesNotSaveOrPublishWhenLookupFails(){var id=UUID.randomUUID();when(helper.execute(id)).thenThrow(new IllegalStateException("lookup"));assertThrows(IllegalStateException.class,()->useCase.execute(id,actor));verify(helper).execute(id);verifyNoInteractions(repository,auditEventRequestedEventSend, prefectureDeactivatedEventSend);}

}
