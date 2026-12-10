package com.rota.facil.journey.business.helpers.trips;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class FindTripByIdAndPrefectureHelperTest {
 @Mock TripRepository repository;
 @InjectMocks FindTripByIdAndPrefectureHelper helper;
 @Test void shouldReturnExistingTrip() {
  var entity = JourneyFixture.trip();
  when(repository.findTripByIdAndPrefectureId(entity.getId(), entity.getPrefectureId())).thenReturn(Optional.of(entity));
  var result = helper.execute(entity.getId(), entity.getPrefectureId());
  assertEquals(entity.getId(), result.getId());
  assertEquals(entity.getName(), result.getName());
  assertEquals(entity.getPrefectureId(), result.getPrefectureId());
  verify(repository).findTripByIdAndPrefectureId(entity.getId(), entity.getPrefectureId());
 }
 @Test void shouldRejectMissingTrip() {
  var entity = JourneyFixture.trip();
  when(repository.findTripByIdAndPrefectureId(entity.getId(), entity.getPrefectureId())).thenReturn(Optional.empty());
  assertThrows(TripNotFoundException.class, () -> helper.execute(entity.getId(), entity.getPrefectureId()));
  verify(repository).findTripByIdAndPrefectureId(entity.getId(), entity.getPrefectureId());
 }

 @Test void shouldLockTripForMutation() {
  var entity = JourneyFixture.trip();
  when(repository.findByIdAndPrefectureIdForUpdate(entity.getId(), entity.getPrefectureId())).thenReturn(Optional.of(entity));
  assertSame(entity, helper.executeForUpdate(entity.getId(), entity.getPrefectureId()));
  verify(repository).findByIdAndPrefectureIdForUpdate(entity.getId(), entity.getPrefectureId());
  verify(repository, never()).findTripByIdAndPrefectureId(any(), any());
 }
 @Test void shouldRejectMissingTripForMutation() {
  var entity = JourneyFixture.trip();
  assertThrows(TripNotFoundException.class, () -> helper.executeForUpdate(entity.getId(), entity.getPrefectureId()));
 }
}
