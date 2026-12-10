package com.rota.facil.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuditTestcontainersIT extends InfrastructureIntegrationSupport {
    @Test
    void institutionMessagesIdentifyActorResourceAndActualFieldChanges() throws Exception {
        var tenant = tenant();
        var institution = postJson("/places/institutions", tenant.admin().token(),
                Map.of("name", "Escola A", "latitude", -3.7, "longitude", -38.5));
        UUID id = UUID.fromString(institution.get("id").asString());
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                assertEquals("Conta ADMIN criou a instituição \"Escola A\".", description(id, "CREATE")));

        mvc.perform(put("/places/institutions/" + id).header("Authorization", "Bearer " + tenant.admin().token())
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("name", "Escola B", "latitude", -3.7, "longitude", -38.5))))
                .andExpect(status().isOk());
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertEquals("Conta ADMIN atualizou a instituição \"Escola A\": nome de \"Escola A\" para \"Escola B\".", description(id, "UPDATE"));
            assertEquals("Escola A", data(id, "UPDATE", "before_data").get("name").asString());
            assertEquals("Escola B", data(id, "UPDATE", "after_data").get("name").asString());
            assertEquals(json.readTree("[\"name\"]"), data(id, "UPDATE", "changed_fields"));
            assertEquals(-3.7, data(id, "UPDATE", "after_data").get("latitude").asDouble());
        });

        mvc.perform(delete("/places/institutions/" + id).header("Authorization", "Bearer " + tenant.admin().token()))
                .andExpect(status().isNoContent());
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                assertEquals("Conta ADMIN desativou a instituição \"Escola B\".", description(id, "DELETE")));
    }

    @Test
    void ownAccountRenameKeepsOriginalActorAndDoesNotRecordCredentials() throws Exception {
        var tenant = tenant();
        String newEmail = UUID.randomUUID() + "@example.test";
        mvc.perform(put("/users/update").header("Authorization", "Bearer " + tenant.admin().token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "Ana Nova", "email", newEmail))))
                .andExpect(status().isOk());
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            String message = description(tenant.admin().id(), "UPDATE");
            assertTrue(message.startsWith("Conta ADMIN atualizou a própria conta \"Conta ADMIN\":"));
            assertTrue(message.contains("nome de \"Conta ADMIN\" para \"Ana Nova\""));
            assertTrue(message.contains("e-mail de \"" + tenant.admin().email() + "\" para \"" + newEmail + "\""));
            assertEquals("Conta ADMIN", jdbc.queryForObject("SELECT actor_name FROM audit_events WHERE resource_id = ?", String.class, tenant.admin().id()));
            assertEquals(tenant.admin().email(), jdbc.queryForObject("SELECT actor_email FROM audit_events WHERE resource_id = ?", String.class, tenant.admin().id()));
            var before = data(tenant.admin().id(), "UPDATE", "before_data");
            var after = data(tenant.admin().id(), "UPDATE", "after_data");
            assertFalse(before.has("password")); assertFalse(after.has("password"));
            assertEquals(json.readTree("[\"name\",\"email\"]"), data(tenant.admin().id(), "UPDATE", "changed_fields"));
        });
    }

    @Test
    void routeAuditCapturesAssociationChangesAndPersistsDescriptionsLongerThan500Characters() throws Exception {
        var tenant = tenant();
        var oldResources = resources(tenant);
        var route = postJson("/routes", tenant.admin().token(), routeRequest(oldResources, "Rota antiga", List.of()));
        UUID id = UUID.fromString(route.get("id").asString());
        var newResources = resources(tenant);
        mvc.perform(put("/routes/" + id).header("Authorization", "Bearer " + tenant.admin().token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(routeRequest(newResources, "Rota nova", List.of("MONDAY")))))
                .andExpect(status().isOk());
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            String message = description(id, "UPDATE");
            assertTrue(message.contains("nome de \"Rota antiga\" para \"Rota nova\""));
            assertTrue(message.contains(oldResources.plate())); assertTrue(message.contains(newResources.plate()));
            assertTrue(message.length() > 500);
            var changed = data(id, "UPDATE", "changed_fields");
            assertEquals(json.readTree("[\"name\",\"daysOfWeek\",\"institutions\",\"boardPoints\",\"vehicles\"]"), changed);
            assertEquals(oldResources.institutionId().toString(), data(id, "UPDATE", "before_data").get("institutions").get(0).get("id").asString());
            assertEquals(newResources.institutionId().toString(), data(id, "UPDATE", "after_data").get("institutions").get(0).get("id").asString());
        });
    }

    @Test
    void prefectureDeactivationGetsManagerIdentityFromAuthenticatedPrincipal() throws Exception {
        var tenant = tenant();
        var manager = account(tenant.id(), "SUPERUSER");
        mvc.perform(delete("/prefectures/" + tenant.id()).header("Authorization", "Bearer " + manager.token()))
                .andExpect(status().isOk());
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertTrue(description(tenant.id(), "DELETE").startsWith("Conta SUPERUSER desativou a prefeitura \"Prefeitura "));
            assertEquals(manager.id(), jdbc.queryForObject("SELECT actor_id FROM audit_events WHERE resource_id = ? AND action = 'DELETE'", UUID.class, tenant.id()));
            assertEquals(tenant.id(), jdbc.queryForObject("SELECT prefecture_id FROM audit_events WHERE resource_id = ? AND action = 'DELETE'", UUID.class, tenant.id()));
        });
    }

    private String description(UUID id, String action) {
        return jdbc.queryForObject("SELECT description FROM audit_events WHERE resource_id = ? AND action = ?", String.class, id, action);
    }

    private JsonNode data(UUID id, String action, String column) {
        return json.readTree(jdbc.queryForObject("SELECT " + column + "::text FROM audit_events WHERE resource_id = ? AND action = ?", String.class, id, action));
    }
}
