package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ValidateBoardPointDeactivationEventTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID boardPointId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var event = new ValidateBoardPointDeactivationEvent(boardPointId);
        assertEquals(boardPointId, event.boardPointId());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID boardPointId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var first = new ValidateBoardPointDeactivationEvent(boardPointId);
        var second = new ValidateBoardPointDeactivationEvent(boardPointId);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
