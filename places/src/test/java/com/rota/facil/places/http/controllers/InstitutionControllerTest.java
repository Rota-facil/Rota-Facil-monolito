package com.rota.facil.places.http.controllers;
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

@ExtendWith(MockitoExtension.class) class InstitutionControllerTest { @Mock CreateInstitutionUseCase createCase; @Mock UpdateInstitutionUseCase updateCase; @Mock DeleteInstitutionUseCase deleteCase; @Mock FetchInstitutionUseCase fetchCase; @Mock ListInstitutionsUseCase listCase; @InjectMocks InstitutionController controller; @Test void createSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); var req=new CreateInstitutionRequest(e.getName(),e.getLatitude(),e.getLongitude()); var expected=new CreateInstitutionResponse(id,pid,e.getName(),e.getLatitude(),e.getLongitude()); when(createCase.execute(req,u)).thenReturn(expected); var result=controller.createInstitution(req,u); assertEquals(201,result.getStatusCode().value()); assertEquals(expected,result.getBody()); verify(createCase).execute(req,u); }
@Test void createFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); var req=new CreateInstitutionRequest(e.getName(),e.getLatitude(),e.getLongitude()); when(createCase.execute(req,u)).thenThrow(new IllegalStateException("failure")); assertThrows(IllegalStateException.class,()->controller.createInstitution(req,u)); verify(createCase).execute(req,u); }
@Test void updateSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); var req=new UpdateInstitutionRequest(e.getName(),e.getLatitude(),e.getLongitude()); var expected=PlacesFixture.response(e); when(updateCase.execute(id,req,u)).thenReturn(expected); var result=controller.updateInstitution(id,req,u); assertEquals(200,result.getStatusCode().value()); assertEquals(expected,result.getBody()); verify(updateCase).execute(id,req,u); }
@Test void updateFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); var req=new UpdateInstitutionRequest(e.getName(),e.getLatitude(),e.getLongitude()); when(updateCase.execute(id,req,u)).thenThrow(new IllegalStateException("failure")); assertThrows(IllegalStateException.class,()->controller.updateInstitution(id,req,u)); verify(updateCase).execute(id,req,u); }
@Test void fetchSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId();  var expected=PlacesFixture.response(e); when(fetchCase.execute(id,u)).thenReturn(expected); var result=controller.fetchInstitution(id,u); assertEquals(200,result.getStatusCode().value()); assertEquals(expected,result.getBody()); verify(fetchCase).execute(id,u); }
@Test void fetchFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId();  when(fetchCase.execute(id,u)).thenThrow(new IllegalStateException("failure")); assertThrows(IllegalStateException.class,()->controller.fetchInstitution(id,u)); verify(fetchCase).execute(id,u); }
@Test void listSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); var pageable=PageRequest.of(0,10); var expected=new PageImpl<InstitutionResponse>(List.of(PlacesFixture.response(e))); when(listCase.execute(pageable,u)).thenReturn(expected); var result=controller.listInstitutions(pageable,u); assertEquals(200,result.getStatusCode().value()); assertEquals(expected,result.getBody()); verify(listCase).execute(pageable,u); }
@Test void listFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId(); var pageable=PageRequest.of(0,10); when(listCase.execute(pageable,u)).thenThrow(new IllegalStateException("failure")); assertThrows(IllegalStateException.class,()->controller.listInstitutions(pageable,u)); verify(listCase).execute(pageable,u); }
@Test void deleteSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId();   var result=controller.deleteInstitution(id,u); assertEquals(204,result.getStatusCode().value()); assertNull(result.getBody()); verify(deleteCase).execute(id,u); }
@Test void deleteFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.institution(pid); var id=e.getId();  doThrow(new IllegalStateException("failure")).when(deleteCase).execute(id,u); assertThrows(IllegalStateException.class,()->controller.deleteInstitution(id,u)); verify(deleteCase).execute(id,u); }
 }