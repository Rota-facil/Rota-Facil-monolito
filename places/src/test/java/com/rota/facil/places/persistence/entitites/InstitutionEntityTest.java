package com.rota.facil.places.persistence.entitites;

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

class InstitutionEntityTest {
 @Test void shouldUpdateAllProvidedFields() {
  UUID prefectureId = UUID.randomUUID();
  var entity = PlacesFixture.institution(prefectureId);
  entity.update(new UpdateInstitutionData("Novo local", -7.0, -39.0));
  assertEquals("Novo local", entity.getName());
  assertEquals(-7.0, entity.getLatitude());
  assertEquals(-39.0, entity.getLongitude());
  assertEquals(-39.0, entity.getGeom().getX());
  assertEquals(-7.0, entity.getGeom().getY());
  assertEquals(4326, entity.getGeom().getSRID());
  assertEquals(prefectureId, entity.getPrefectureId());
 }
 @Test void shouldPreserveFieldsWhenUpdateIsNull() {
  UUID prefectureId = UUID.randomUUID();
  var entity = PlacesFixture.institution(prefectureId);
  var original = PlacesFixture.response(entity);
  entity.update(new UpdateInstitutionData(null, null, null));
  assertEquals(original, PlacesFixture.response(entity));
 }
 @Test void shouldDeactivateInitiallyActiveEntity() {
  UUID prefectureId = UUID.randomUUID();
  var entity = PlacesFixture.institution(prefectureId);
  assertTrue(entity.getActive());
  entity.deactivate();
  assertFalse(entity.getActive());
 }
}
