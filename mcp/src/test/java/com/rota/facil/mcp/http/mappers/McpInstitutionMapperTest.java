package com.rota.facil.mcp.http.mappers;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.mcp.http.dto.request.institutions.*;
import com.rota.facil.mcp.http.dto.request.updates.*;
import com.rota.facil.places.http.dto.request.institutions.*;
import com.rota.facil.places.http.dto.response.institutions.*;

class McpInstitutionMapperTest {
    private final McpInstitutionMapper mapper = Mappers.getMapper(McpInstitutionMapper.class);

    @Test
    void shouldMapCreateRequest() {
        var source = new McpInstitutionRequest("Escola", -6.1, -38.2);
        assertEquals(new CreateInstitutionRequest("Escola", -6.1, -38.2), mapper.map(source));
    }

    @Test
    void shouldMapUpdateRequest() {
        var source = new McpInstitutionUpdateRequest("Escola", -6.1, -38.2);
        assertEquals(new UpdateInstitutionRequest("Escola", -6.1, -38.2), mapper.map(source));
    }

    @Test
    void shouldMapResponse() {
        var source = new InstitutionResponse(UUID.randomUUID(), UUID.randomUUID(), "Escola", -6.1, -38.2, LocalDateTime.of(2026, 1, 1, 8, 0));
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.name(), result.name());
        assertEquals(source.latitude(), result.latitude());
        assertEquals(source.longitude(), result.longitude());
        assertEquals(source.createdAt(), result.createdAt());
    }

    @Test
    void shouldMapCreateResponse() {
        var source = new CreateInstitutionResponse(UUID.randomUUID(), UUID.randomUUID(), "Escola", -6.1, -38.2);
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.name(), result.name());
        assertEquals(source.latitude(), result.latitude());
        assertEquals(source.longitude(), result.longitude());
    }

    @Test
    void shouldReturnNullForNullInputs() {
        assertNull(mapper.map((McpInstitutionRequest) null));
        assertNull(mapper.map((McpInstitutionUpdateRequest) null));
        assertNull(mapper.map((InstitutionResponse) null));
        assertNull(mapper.map((CreateInstitutionResponse) null));
    }
}
