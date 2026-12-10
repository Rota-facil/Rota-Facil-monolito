package com.rota.facil.messaging.audit;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AuditDetailsTest {
    @Test
    void describesOnlyActualChangesWithOldAndNewValues() {
        var before = AuditDetails.snapshot("name", "Escola A", "latitude", -3.7, "email", null);
        var after = AuditDetails.snapshot("name", "Escola B", "latitude", -3.7, "email", null);
        assertEquals(List.of("name"), AuditDetails.changedFields(before, after));
        assertEquals("Ana atualizou a instituição \"Escola A\": nome de \"Escola A\" para \"Escola B\".",
                AuditDetails.updated("Ana", "a instituição", "Escola A", UUID.randomUUID(), before, after));
    }

    @Test
    void describesNullTransitionsWithoutThrowingOrClaimingUnchangedFields() {
        var before = AuditDetails.snapshot("driver", null, "name", "Ônibus");
        var after = AuditDetails.snapshot("driver", "José", "name", "Ônibus");
        assertEquals(List.of("driver"), AuditDetails.changedFields(before, after));
        assertTrue(AuditDetails.updated("Ana", "o veículo", "ABC1234", UUID.randomUUID(), before, after)
                .contains("motorista de não informado para \"José\""));
        assertTrue(AuditDetails.updated("Ana", "o veículo", "ABC1234", UUID.randomUUID(), after, before)
                .contains("motorista de \"José\" para não informado"));
    }

    @Test
    void capturesDeepImmutableSnapshotsAndNormalizesUnorderedCollections() {
        var nested = new LinkedHashMap<String,Object>(); nested.put("name", "Antigo");
        var items = new ArrayList<>(List.of(nested));
        var snapshot = AuditDetails.snapshot("items", items, "daysOfWeek", Set.of("MONDAY", "FRIDAY"));
        nested.put("name", "Novo"); items.clear();
        assertEquals(List.of(Map.of("name", "Antigo")), snapshot.get("items"));
        assertEquals(List.of("FRIDAY", "MONDAY"), snapshot.get("daysOfWeek"));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.put("password", "test"));
        assertEquals(List.of(), AuditDetails.changedFields(snapshot,
                AuditDetails.snapshot("items", List.of(Map.of("name", "Antigo")), "daysOfWeek", Set.of("FRIDAY", "MONDAY"))));
    }

    @Test
    void distinguishesNoOpUpdatesAndFallsBackToResourceIdWhenNameIsMissing() {
        UUID id = UUID.randomUUID();
        assertEquals("Ana criou a instituição \"" + id + "\".", AuditDetails.action("Ana", "criou a instituição", null, id));
        assertEquals("Ana enviou uma atualização para a instituição \"Escola A\", sem alterações nos dados.",
                AuditDetails.updated("Ana", "a instituição", "Escola A", id, Map.of(), Map.of()));
    }

    @Test
    void requiresExplicitScalarFieldsInsteadOfSerializingEntities() {
        assertThrows(IllegalArgumentException.class, () -> AuditDetails.snapshot("user", new Object()));
    }
}
