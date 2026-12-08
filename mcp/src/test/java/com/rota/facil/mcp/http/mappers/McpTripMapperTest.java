package com.rota.facil.mcp.http.mappers;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.mcp.http.dto.request.trips.McpCreateTripRequest;
import com.rota.facil.journey.http.dto.request.trips.CreateTripRequest;
import com.rota.facil.journey.http.dto.response.trips.TripResponse;

class McpTripMapperTest {
    private final McpTripMapper mapper = Mappers.getMapper(McpTripMapper.class);

    @Test
    void shouldMapCreateRequest() {
        var source = new McpCreateTripRequest("Viagem", UUID.randomUUID(), UUID.randomUUID());
        assertEquals(new CreateTripRequest(source.name(), source.routeId(), source.vehicleId()), mapper.map(source));
    }

    @Test
    void shouldMapResponse() {
        var source = new TripResponse(UUID.randomUUID(), "Viagem", "Motivo", 12L, -6.1, -38.2, LocalDate.of(2026, 1, 1), null, null, "CANCELLED", List.of());
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.name(), result.name());
        assertEquals(source.reasonOfCancellation(), result.reasonOfCancellation());
        assertEquals(source.students(), result.students());
        assertEquals(source.latitude(), result.latitude());
        assertEquals(source.longitude(), result.longitude());
        assertEquals(source.createdAt(), result.createdAt());
        assertEquals(source.actualStatus(), result.actualStatus());
        assertEquals(source.tripStatus(), result.tripStatus());
    }

    @Test
    void shouldReturnNullForNullInputs() {
        assertNull(mapper.map((McpCreateTripRequest) null));
        assertNull(mapper.map((TripResponse) null));
    }
}
