package com.rota.facil.journey.persistence.entities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.journey.fixture.JourneyFixture;
class RouteEntityTest {
 @Test void shouldStartActive() { assertTrue(JourneyFixture.route().getActive()); }
 @Test void shouldDeactivate() { var route=JourneyFixture.route(); route.deactivate(); assertFalse(route.getActive()); }
}
