package com.rota.facil.journey.business.helpers.routes;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.journey.http.exceptions.RouteNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class FindRouteByIdAndPrefectureIdHelperTest {
 @Mock RouteRepository repository;
 @InjectMocks FindRouteByIdAndPrefectureIdHelper helper;
 @Test void shouldReturnExistingRoute() {
  var entity = JourneyFixture.route();
  when(repository.findByIdAndPrefectureId(entity.getId(), entity.getPrefectureId())).thenReturn(entity);
  var result = helper.execute(entity.getId(), entity.getPrefectureId());
  assertEquals(entity.getId(), result.getId());
  assertEquals(entity.getName(), result.getName());
  assertEquals(entity.getPrefectureId(), result.getPrefectureId());
  verify(repository).findByIdAndPrefectureId(entity.getId(), entity.getPrefectureId());
 }
 @Test void shouldRejectMissingRoute() {
  var entity = JourneyFixture.route();
  when(repository.findByIdAndPrefectureId(entity.getId(), entity.getPrefectureId())).thenReturn(null);
  assertThrows(RouteNotFoundException.class, () -> helper.execute(entity.getId(), entity.getPrefectureId()));
  verify(repository).findByIdAndPrefectureId(entity.getId(), entity.getPrefectureId());
 }
}
