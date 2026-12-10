package com.rota.facil.places.business.useCases.institutions;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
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
import org.springframework.data.domain.*;
import org.mapstruct.factory.Mappers;

@ExtendWith(MockitoExtension.class) class CreateInstitutionUseCaseTest { @Mock InstitutionRepository repo; @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend; @InjectMocks CreateInstitutionUseCase useCase; @Mock InstitutionMapper mapper;
@Test void success() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); var req=new CreateInstitutionRequest("Novo",-6.2,-38.3); var response=new CreateInstitutionResponse(id,pid,req.name(),req.latitude(),req.longitude()); e.setName(req.name()); e.setLatitude(req.latitude()); e.setLongitude(req.longitude()); when(mapper.map(req)).thenReturn(e);when(repo.save(e)).thenReturn(e); when(mapper.map(e)).thenReturn(response); var result=useCase.execute(req,u); assertEquals(req.name(),result.name()); assertEquals(id,result.id()); assertEquals(pid,e.getPrefectureId()); assertEquals(req.longitude(),e.getGeom().getX()); assertEquals(req.latitude(),e.getGeom().getY()); assertEquals(4326,e.getGeom().getSRID()); verify(repo).save(e); verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class)); }
@Test void failure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); var req=new CreateInstitutionRequest("Novo",-6.2,-38.3); var response=new CreateInstitutionResponse(id,pid,req.name(),req.latitude(),req.longitude()); e.setName(req.name()); e.setLatitude(req.latitude()); e.setLongitude(req.longitude()); when(mapper.map(req)).thenReturn(e);when(repo.save(e)).thenThrow(new IllegalStateException("save")); assertThrows(IllegalStateException.class,()->useCase.execute(req,u)); verifyNoInteractions(auditEventRequestedEventSend); } }