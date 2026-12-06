package com.rota.facil.places.business.helpers.institutions;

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
class FindInstitutionByNameHelperTest {
 @Mock InstitutionRepository repository;
 @InjectMocks FindInstitutionByNameHelper helper;
 @Test void shouldFindActiveRecordForPrefecture() {
  UUID prefectureId = UUID.randomUUID();
  var entity = PlacesFixture.institution(prefectureId);
  when(repository.findByNameIgnoreCaseAndPrefectureIdAndActiveTrue(entity.getName(), prefectureId)).thenReturn(Optional.of(entity));
  assertSame(entity, helper.execute(entity.getName(), prefectureId));
  verify(repository).findByNameIgnoreCaseAndPrefectureIdAndActiveTrue(entity.getName(), prefectureId);
 }
 @Test void shouldThrowWhenRecordNotFound() {
  UUID prefectureId = UUID.randomUUID();
  var entity = PlacesFixture.institution(prefectureId);
  when(repository.findByNameIgnoreCaseAndPrefectureIdAndActiveTrue(entity.getName(), prefectureId)).thenReturn(Optional.empty());
  assertThrows(InstitutionNotFoundException.class, () -> helper.execute(entity.getName(), prefectureId));
  verify(repository).findByNameIgnoreCaseAndPrefectureIdAndActiveTrue(entity.getName(), prefectureId);
 }
}
