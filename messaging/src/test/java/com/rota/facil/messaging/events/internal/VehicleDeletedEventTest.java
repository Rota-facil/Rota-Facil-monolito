package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class VehicleDeletedEventTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID vehicleId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var event = new VehicleDeletedEvent(vehicleId);
        assertEquals(vehicleId, event.vehicleId());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID vehicleId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var first = new VehicleDeletedEvent(vehicleId);
        var second = new VehicleDeletedEvent(vehicleId);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
