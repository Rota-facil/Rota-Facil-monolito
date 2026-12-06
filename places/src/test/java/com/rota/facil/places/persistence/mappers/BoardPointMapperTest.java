package com.rota.facil.places.persistence.mappers;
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

class BoardPointMapperTest { final BoardPointMapper mapper=Mappers.getMapper(BoardPointMapper.class);
 @Test void create() { var req=new CreateBoardPointRequest("Novo",-6.2,-38.3); var e=mapper.map(req); assertEquals(req.name(),e.getName()); assertEquals(req.latitude(),e.getLatitude()); assertEquals(req.longitude(),e.getLongitude()); }
 @Test void update() { var req=new UpdateBoardPointRequest("Novo",-6.2,-38.3); var d=mapper.map(req); assertEquals(req.name(),d.name()); assertEquals(req.latitude(),d.latitude()); assertEquals(req.longitude(),d.longitude()); }
 @Test void responses() { var e=PlacesFixture.boardPoint(UUID.randomUUID()); var r=mapper.map(e); assertEquals(e.getId(),r.id()); assertEquals(e.getPrefectureId(),r.prefectureId()); assertEquals(e.getName(),r.name()); assertEquals(e.getLatitude(),r.latitude()); assertEquals(e.getLongitude(),r.longitude()); assertEquals(PlacesFixture.response(e),mapper.mapToResponse(e)); }
 @Test void nullInputs() { assertNull(mapper.map((CreateBoardPointRequest)null)); assertNull(mapper.map((UpdateBoardPointRequest)null)); assertNull(mapper.map((BoardPointEntity)null)); assertNull(mapper.mapToResponse(null)); } }