package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class PrefectureDeactivatedEventTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var event = new PrefectureDeactivatedEvent(prefectureId);
        assertEquals(prefectureId, event.prefectureId());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var first = new PrefectureDeactivatedEvent(prefectureId);
        var second = new PrefectureDeactivatedEvent(prefectureId);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
