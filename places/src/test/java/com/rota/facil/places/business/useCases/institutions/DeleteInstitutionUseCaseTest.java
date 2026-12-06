package com.rota.facil.places.business.useCases.institutions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import com.rota.facil.places.fixture.PlacesFixture;
import com.rota.facil.places.business.useCases.institutions.*;
import com.rota.facil.places.business.helpers.institutions.*;
import com.rota.facil.places.http.dto.request.institutions.*;
import com.rota.facil.places.http.dto.response.institutions.*;
import com.rota.facil.places.persistence.entitites.*;
import com.rota.facil.places.persistence.mappers.*;
import com.rota.facil.places.persistence.repositories.*;
import com.rota.facil.places.domain.*;
import com.rota.facil.places.http.exceptions.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.messaging.events.internal.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.mapstruct.factory.Mappers;

@ExtendWith(MockitoExtension.class) class DeleteInstitutionUseCaseTest { @Mock InstitutionRepository repo; @Mock ApplicationEventPublisher events; @InjectMocks DeleteInstitutionUseCase useCase; @Mock FindInstitutionByIdHelper helper;
@Test void success() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); when(helper.execute(id,pid)).thenReturn(e); useCase.execute(id,u); assertFalse(e.getActive()); var order=inOrder(events,repo); order.verify(events).publishEvent(new ValidateInstitutionDeactivationEvent(id)); order.verify(repo).save(e); order.verify(events).publishEvent(any(AuditEventRequestedEvent.class)); }
@Test void failure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); when(helper.execute(id,pid)).thenReturn(e); doThrow(new IllegalStateException("blocked")).when(events).publishEvent(new ValidateInstitutionDeactivationEvent(id)); assertThrows(IllegalStateException.class,()->useCase.execute(id,u)); assertTrue(e.getActive()); verifyNoInteractions(repo); verify(events,never()).publishEvent(any(AuditEventRequestedEvent.class)); } }