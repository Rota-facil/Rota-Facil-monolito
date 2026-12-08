package com.rota.facil.client.http.dto.request.mcp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tools.jackson.databind.ObjectMapper;
import java.util.List;

class McpHttpClientRequestTest {
    @Test void shouldSerializeExternalPropertyNames() {
        var mapper = new ObjectMapper();
        var tool = new McpHttpClientToolsRequest("mcp", "rota", "tunnel", "test-token", "never");
        var node = mapper.readTree(mapper.writeValueAsString(new McpHttpClientRequest("model", "input", true, List.of(tool), "previous")));
        assertEquals("previous", node.path("previous_response_id").asText());
        assertEquals("model", node.path("model").asText());
        assertEquals("input", node.path("input").asText());
        assertTrue(node.path("store").asBoolean());
        var item = node.path("tools").get(0);
        assertEquals("rota", item.path("server_label").asText());
        assertEquals("tunnel", item.path("tunnel_id").asText());
        assertEquals("never", item.path("require_approval").asText());
        assertFalse(node.has("previousResponseId"));
    }

}
