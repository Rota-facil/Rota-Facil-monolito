package com.rota.facil.mcp.http.mappers;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.mcp.http.dto.request.boardPoints.*;
import com.rota.facil.mcp.http.dto.request.updates.*;
import com.rota.facil.places.http.dto.request.boardpoints.*;
import com.rota.facil.places.http.dto.response.boardpoints.*;

class McpBoardPointMapperTest {
    private final McpBoardPointMapper mapper = Mappers.getMapper(McpBoardPointMapper.class);

    @Test
    void shouldMapCreateRequest() {
        var source = new McpBoardPointRequest(UUID.randomUUID(), UUID.randomUUID(), "Escola", -6.1, -38.2);
        assertEquals(new CreateBoardPointRequest("Escola", -6.1, -38.2), mapper.map(source));
    }

    @Test
    void shouldMapUpdateRequest() {
        var source = new McpBoardPointUpdateRequest("Escola", -6.1, -38.2);
        assertEquals(new UpdateBoardPointRequest("Escola", -6.1, -38.2), mapper.map(source));
    }

    @Test
    void shouldMapResponse() {
        var source = new BoardPointResponse(UUID.randomUUID(), UUID.randomUUID(), "Escola", -6.1, -38.2, LocalDateTime.of(2026, 1, 1, 8, 0));
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.name(), result.name());
        assertEquals(source.latitude(), result.latitude());
        assertEquals(source.longitude(), result.longitude());
    }

    @Test
    void shouldMapCreateResponse() {
        var source = new CreateBoardPointResponse(UUID.randomUUID(), UUID.randomUUID(), "Escola", -6.1, -38.2);
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.name(), result.name());
        assertEquals(source.latitude(), result.latitude());
        assertEquals(source.longitude(), result.longitude());
    }

    @Test
    void shouldReturnNullForNullInputs() {
        assertNull(mapper.map((McpBoardPointRequest) null));
        assertNull(mapper.map((McpBoardPointUpdateRequest) null));
        assertNull(mapper.map((BoardPointResponse) null));
        assertNull(mapper.map((CreateBoardPointResponse) null));
    }
}
