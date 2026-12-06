package com.rota.facil.places.http.controllers;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import com.rota.facil.places.fixture.PlacesFixture;
import com.rota.facil.places.business.useCases.boardpoints.*;
import com.rota.facil.places.business.helpers.boardpoints.*;
import com.rota.facil.places.http.dto.request.boardpoints.*;
import com.rota.facil.places.http.dto.response.boardpoints.*;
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

@ExtendWith(MockitoExtension.class) class BoardPointControllerTest { @Mock CreateBoardPointUseCase createCase; @Mock UpdateBoardPointUseCase updateCase; @Mock DeleteBoardPointUseCase deleteCase; @Mock FetchBoardPointUseCase fetchCase; @Mock ListBoardPointsUseCase listCase; @InjectMocks BoardPointController controller; @Test void createSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId(); var req=new CreateBoardPointRequest(e.getName(),e.getLatitude(),e.getLongitude()); var expected=new CreateBoardPointResponse(id,pid,e.getName(),e.getLatitude(),e.getLongitude()); when(createCase.execute(req,u)).thenReturn(expected); var result=controller.createBoardPoints(req,u); assertEquals(201,result.getStatusCode().value()); assertEquals(expected,result.getBody()); verify(createCase).execute(req,u); }
@Test void createFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId(); var req=new CreateBoardPointRequest(e.getName(),e.getLatitude(),e.getLongitude()); when(createCase.execute(req,u)).thenThrow(new IllegalStateException("failure")); assertThrows(IllegalStateException.class,()->controller.createBoardPoints(req,u)); verify(createCase).execute(req,u); }
@Test void updateSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId(); var req=new UpdateBoardPointRequest(e.getName(),e.getLatitude(),e.getLongitude()); var expected=PlacesFixture.response(e); when(updateCase.execute(id,req,u)).thenReturn(expected); var result=controller.updateBoardPoint(id,req,u); assertEquals(200,result.getStatusCode().value()); assertEquals(expected,result.getBody()); verify(updateCase).execute(id,req,u); }
@Test void updateFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId(); var req=new UpdateBoardPointRequest(e.getName(),e.getLatitude(),e.getLongitude()); when(updateCase.execute(id,req,u)).thenThrow(new IllegalStateException("failure")); assertThrows(IllegalStateException.class,()->controller.updateBoardPoint(id,req,u)); verify(updateCase).execute(id,req,u); }
@Test void fetchSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId();  var expected=PlacesFixture.response(e); when(fetchCase.execute(id,u)).thenReturn(expected); var result=controller.fetchBoardPoint(id,u); assertEquals(200,result.getStatusCode().value()); assertEquals(expected,result.getBody()); verify(fetchCase).execute(id,u); }
@Test void fetchFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId();  when(fetchCase.execute(id,u)).thenThrow(new IllegalStateException("failure")); assertThrows(IllegalStateException.class,()->controller.fetchBoardPoint(id,u)); verify(fetchCase).execute(id,u); }
@Test void listSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId(); var pageable=PageRequest.of(0,10); var expected=new PageImpl<BoardPointResponse>(List.of(PlacesFixture.response(e))); when(listCase.execute(pageable,u)).thenReturn(expected); var result=controller.listBoardPoints(pageable,u); assertEquals(200,result.getStatusCode().value()); assertEquals(expected,result.getBody()); verify(listCase).execute(pageable,u); }
@Test void listFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId(); var pageable=PageRequest.of(0,10); when(listCase.execute(pageable,u)).thenThrow(new IllegalStateException("failure")); assertThrows(IllegalStateException.class,()->controller.listBoardPoints(pageable,u)); verify(listCase).execute(pageable,u); }
@Test void deleteSuccess() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId();   var result=controller.deleteBoardPoint(id,u); assertEquals(204,result.getStatusCode().value()); assertNull(result.getBody()); verify(deleteCase).execute(id,u); }
@Test void deleteFailure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId();  doThrow(new IllegalStateException("failure")).when(deleteCase).execute(id,u); assertThrows(IllegalStateException.class,()->controller.deleteBoardPoint(id,u)); verify(deleteCase).execute(id,u); }
 }