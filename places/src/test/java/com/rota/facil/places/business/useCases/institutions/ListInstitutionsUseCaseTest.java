package com.rota.facil.places.business.useCases.institutions;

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

@ExtendWith(MockitoExtension.class)
class ListInstitutionsUseCaseTest {
 @Mock InstitutionRepository repository;
 @Mock InstitutionMapper mapper;
 @InjectMocks ListInstitutionsUseCase useCase;
 @Test void shouldMapPageForCurrentPrefecture() {
  UUID prefectureId = UUID.randomUUID();
  var entity = PlacesFixture.institution(prefectureId);
  var user = PlacesFixture.user(prefectureId);
  var pageable = PageRequest.of(0, 10);
  var expected = PlacesFixture.response(entity);
  when(repository.findAllByPrefectureIdAndActiveTrue(prefectureId, pageable)).thenReturn(new PageImpl<>(List.of(entity), pageable, 1));
  when(mapper.mapToResponse(entity)).thenReturn(expected);
  var result = useCase.execute(pageable, user);
  assertEquals(List.of(expected), result.getContent());
  assertEquals(1L, result.getTotalElements());
  verify(repository).findAllByPrefectureIdAndActiveTrue(prefectureId, pageable);
  verify(mapper).mapToResponse(entity);
 }
 @Test void shouldReturnEmptyPageWithoutMapping() {
  UUID prefectureId = UUID.randomUUID();
  var pageable = PageRequest.of(0, 10);
  when(repository.findAllByPrefectureIdAndActiveTrue(prefectureId, pageable)).thenReturn(Page.empty(pageable));
  assertTrue(useCase.execute(pageable, PlacesFixture.user(prefectureId)).isEmpty());
  verify(repository).findAllByPrefectureIdAndActiveTrue(prefectureId, pageable);
  verifyNoInteractions(mapper);
 }
}
