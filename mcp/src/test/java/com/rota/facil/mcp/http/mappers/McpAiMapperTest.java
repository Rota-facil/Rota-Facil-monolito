package com.rota.facil.mcp.http.mappers;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class McpAiMapperTest {
    @Test void shouldMapQuestionAndToolConfiguration() {
        var mapper = new McpAiMapper();
        ReflectionTestUtils.setField(mapper, "tunnelId", "test-tunnel");
        var result = mapper.map("test-token", new RadarQuestionRequest(null, "Rotas?"), List.of());
        assertEquals("gpt-5.4-mini", result.model());
        assertTrue(result.input().contains("Rotas?"));
        assertTrue(result.store());
        assertNull(result.previousResponseId());
        assertEquals(1, result.tools().size());
        var tool = result.tools().getFirst();
        assertEquals("mcp", tool.type());
        assertEquals("rota_facil", tool.serverLabel());
        assertEquals("test-tunnel", tool.tunnelId());
        assertEquals("test-token", tool.authorization());
        assertEquals("never", tool.requireApproval());
    }
    @Test void shouldPreservePreviousResponseAndFileMetadata() {
        var mapper = new McpAiMapper();
        ReflectionTestUtils.setField(mapper, "tunnelId", "test-tunnel");
        var file = McpFixture.file();
        var result = mapper.map("test-token", new RadarQuestionRequest("r1", "Analise"), List.of(file));
        assertEquals("r1", result.previousResponseId());
        assertTrue(result.input().contains("Analise"));
        assertTrue(result.input().contains(file.getOriginalFilename()));
        assertTrue(result.input().contains(file.getId().toString()));
    }
}
