package com.rota.facil.journey.persistence.entities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.domain.Progress;
class TripEntityTest {
 @Test void shouldStartWithoutStudents() { var trip=JourneyFixture.trip(); assertEquals(0L,trip.getStudents()); assertEquals(Progress.NOT_STARTED,trip.getActualStatus()); }
 @Test void shouldIncreaseStudents() { var trip=JourneyFixture.trip(); trip.increaseStudents(); assertEquals(1L,trip.getStudents()); }
 @Test void shouldDecreaseStudents() { var trip=JourneyFixture.trip(); trip.increaseStudents(); trip.decreaseStudents(); assertEquals(0L,trip.getStudents()); }
 @Test void shouldDeactivate() { var trip=JourneyFixture.trip(); trip.deactivate(); assertFalse(trip.isActive()); }
 @Test void shouldCompareById() { var trip=JourneyFixture.trip(); var other=JourneyFixture.trip(); other.setId(trip.getId()); assertEquals(trip,other); assertEquals(trip.hashCode(),other.hashCode()); assertNotEquals(trip,JourneyFixture.trip()); }
 @Test void shouldUpdateCoordinates() { var trip=JourneyFixture.trip(); trip.updateCoordinates(-6.1,-38.2); assertEquals(-6.1,trip.getLatitude()); assertEquals(-38.2,trip.getLongitude()); assertEquals(4326,trip.getGeom().getSRID()); assertEquals(-38.2,trip.getGeom().getX()); assertEquals(-6.1,trip.getGeom().getY()); }
}
