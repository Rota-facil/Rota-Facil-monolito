package com.rota.facil.places.business.useCases.boardpoints;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.places.fixture.PlacesFixture;
import com.rota.facil.places.persistence.entitites.*;
import com.rota.facil.places.persistence.repositories.*;
import com.rota.facil.places.persistence.mappers.*;
import com.rota.facil.places.http.exceptions.*;
import com.rota.facil.places.http.dto.response.boardpoints.*;
import com.rota.facil.places.http.dto.response.institutions.*;
import com.rota.facil.places.domain.*;
import com.rota.facil.places.business.helpers.boardpoints.FindBoardPointByNameHelper;

@ExtendWith(MockitoExtension.class)
class FetchBoardPointByNameUseCaseTest {
 @Mock FindBoardPointByNameHelper helper;
 @Mock BoardPointMapper mapper;
 @InjectMocks FetchBoardPointByNameUseCase useCase;
 @Test void shouldReturnMappedRecord() {
  UUID prefectureId = UUID.randomUUID();
  var entity = PlacesFixture.boardPoint(prefectureId);
  var user = PlacesFixture.user(prefectureId);
  var expected = PlacesFixture.response(entity);
  when(helper.execute(entity.getName(), prefectureId)).thenReturn(entity);
  when(mapper.mapToResponse(entity)).thenReturn(expected);
  var actual = useCase.execute(entity.getName(), user);
  assertEquals(expected, actual);
  assertEquals(prefectureId, actual.prefectureId());
  verify(helper).execute(entity.getName(), prefectureId);
  verify(mapper).mapToResponse(entity);
 }
 @Test void shouldPropagateNotFoundWithoutMapping() {
  UUID prefectureId = UUID.randomUUID();
  var entity = PlacesFixture.boardPoint(prefectureId);
  var user = PlacesFixture.user(prefectureId);
  when(helper.execute(entity.getName(), prefectureId)).thenThrow(new BoardPointNotFoundException("Registro inexistente"));
  assertThrows(BoardPointNotFoundException.class, () -> useCase.execute(entity.getName(), user));
  verify(helper).execute(entity.getName(), prefectureId);
  verifyNoInteractions(mapper);
 }
}
