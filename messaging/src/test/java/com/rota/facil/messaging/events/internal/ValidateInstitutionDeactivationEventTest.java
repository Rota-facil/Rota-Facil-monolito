package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ValidateInstitutionDeactivationEventTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID institutionId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var event = new ValidateInstitutionDeactivationEvent(institutionId);
        assertEquals(institutionId, event.institutionId());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID institutionId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var first = new ValidateInstitutionDeactivationEvent(institutionId);
        var second = new ValidateInstitutionDeactivationEvent(institutionId);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
