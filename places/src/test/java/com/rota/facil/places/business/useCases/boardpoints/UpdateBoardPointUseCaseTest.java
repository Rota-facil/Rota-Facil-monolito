package com.rota.facil.places.business.useCases.boardpoints;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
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
import org.springframework.data.domain.*;
import org.mapstruct.factory.Mappers;

@ExtendWith(MockitoExtension.class) class UpdateBoardPointUseCaseTest { @Mock BoardPointRepository repo; @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend; @InjectMocks UpdateBoardPointUseCase useCase; @Mock FindBoardPointByIdHelper helper; @Mock BoardPointMapper mapper;
@Test void success() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId(); var req=new UpdateBoardPointRequest("Novo",-6.2,-38.3);when(helper.execute(id,pid)).thenReturn(e); when(mapper.map(req)).thenReturn(new UpdateBoardPointData(req.name(),req.latitude(),req.longitude())); when(repo.save(e)).thenReturn(e); when(mapper.mapToResponse(e)).thenAnswer(i->PlacesFixture.response(e)); var result=useCase.execute(id,req,u); assertEquals(req.name(),result.name()); assertEquals(req.latitude(),result.latitude()); assertEquals(req.longitude(),result.longitude()); assertEquals(id,result.id()); verify(repo).save(e); verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class)); }
@Test void failure() { var pid=UUID.randomUUID(); var u=PlacesFixture.user(pid); u.setRole(Role.ADMIN); u.setName("Admin teste"); u.setEmail("admin@example.test"); var e=PlacesFixture.boardPoint(pid); var id=e.getId(); var req=new UpdateBoardPointRequest("Novo",-6.2,-38.3);when(helper.execute(id,pid)).thenThrow(new BoardPointNotFoundException()); assertThrows(BoardPointNotFoundException.class,()->useCase.execute(id,req,u)); verifyNoInteractions(repo,mapper,auditEventRequestedEventSend); } }