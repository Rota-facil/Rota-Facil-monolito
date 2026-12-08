package com.rota.facil.mcp.http.mappers;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.mcp.http.dto.request.drivers.*;
import com.rota.facil.users.http.dto.request.users.*;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.users.domain.Role;

class McpDriverMapperTest {
    private final McpDriverMapper mapper = Mappers.getMapper(McpDriverMapper.class);

    @Test
    void shouldMapCreateRequest() {
        var source = new McpCreateDriverRequest("Motorista", "driver@example.test", "12345678900");
        assertEquals(new CreateDriverRequest(source.name(), source.email(), source.cpf()), mapper.map(source));
    }

    @Test
    void shouldMapUpdateRequest() {
        var source = new McpUpdateDriverRequest("Motorista", "driver@example.test", "12345678900");
        assertEquals(new UpdateAccountRequest(source.name(), source.email(), source.cpf()), mapper.map(source));
    }

    @Test
    void shouldMapResponse() {
        var source = new UserResponse(UUID.randomUUID(), null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 5L, 4L, 4.5, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 8, 0));
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.name(), result.name());
        assertEquals(source.email(), result.email());
        assertEquals(source.cpf(), result.cpf());
        assertEquals(source.status(), result.status());
        assertEquals(source.active(), result.active());
        assertEquals(source.trips(), result.trips());
        assertEquals(source.completedTrips(), result.completedTrips());
        assertEquals(source.score(), result.score());
        assertEquals(source.role(), result.role());
        assertEquals(source.createdAt(), result.createdAt());
    }

    @Test
    void shouldReturnNullForNullInputs() {
        assertNull(mapper.map((McpCreateDriverRequest) null));
        assertNull(mapper.map((McpUpdateDriverRequest) null));
        assertNull(mapper.map((UserResponse) null));
    }
}
