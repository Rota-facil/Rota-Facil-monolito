package com.rota.facil.journey.business.helpers.trips;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalTime;
class IsTimeInIntervalHelperTest {
 private final IsTimeInIntervalHelper helper = new IsTimeInIntervalHelper();
 private final LocalTime start = LocalTime.of(7,0), end = LocalTime.of(8,0);
 @Test void shouldAcceptInsideInterval() { assertTrue(helper.execute(LocalTime.of(7,30), start,end)); }
 @Test void shouldAcceptToleranceBoundaries() { assertTrue(helper.execute(start.minusMinutes(6),start,end)); assertTrue(helper.execute(end.plusMinutes(6),start,end)); }
 @Test void shouldRejectBeforeTolerance() { assertFalse(helper.execute(start.minusMinutes(7),start,end)); }
 @Test void shouldRejectAfterTolerance() { assertFalse(helper.execute(end.plusMinutes(7),start,end)); }
}
