package com.rota.facil.journey.business.helpers.trips;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.journey.domain.Delay;
import java.time.LocalTime;
class CalculateDelayHelperTest {
 private final CalculateDelayHelper helper = new CalculateDelayHelper();
 @Test void shouldIdentifyPunctualArrival() { assertEquals(Delay.PUNCTUAL, helper.execute(LocalTime.NOON, LocalTime.NOON)); }
 @Test void shouldIdentifyEarlyArrival() { assertEquals(Delay.EARLY, helper.execute(LocalTime.NOON, LocalTime.NOON.minusMinutes(1))); }
 @Test void shouldIdentifyLateArrival() { assertEquals(Delay.LATE, helper.execute(LocalTime.NOON, LocalTime.NOON.plusMinutes(1))); }
}
