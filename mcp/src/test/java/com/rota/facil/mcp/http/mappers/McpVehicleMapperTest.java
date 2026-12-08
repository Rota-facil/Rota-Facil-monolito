package com.rota.facil.mcp.http.mappers;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.mcp.http.dto.request.vehicles.*;
import com.rota.facil.mcp.http.dto.request.updates.*;
import com.rota.facil.vehicles.http.dto.request.vehicles.*;
import com.rota.facil.vehicles.http.dto.response.vehicles.*;
import com.rota.facil.vehicles.domain.*;

class McpVehicleMapperTest {
    private final McpVehicleMapper mapper = Mappers.getMapper(McpVehicleMapper.class);

    @Test
    void shouldMapCreateRequest() {
        var driver = UUID.randomUUID();
        var source = new McpVehicleRequest(40L, "ABC1D23", VehicleType.BUS);
        assertEquals(new CreateVehicleRequest(driver, source.capacity(), source.plate(), source.vehicleType()), mapper.map(source, driver));
    }

    @Test
    void shouldMapUpdateRequest() {
        var source = new McpVehicleUpdateRequest(UUID.randomUUID(), 40L, "ABC1D23", VehicleStatus.OPERATION);
        assertEquals(new UpdateVehicleRequest(source.driverId(), source.capacity(), source.plate(), source.status()), mapper.map(source));
    }

    @Test
    void shouldMapCreateVehicleResponse() {
        var source = new CreateVehicleResponse(UUID.randomUUID(), null, UUID.randomUUID(), 40L, "ABC1D23", true, VehicleType.BUS, VehicleStatus.OPERATION, "2026-01-01T08:00:00");
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.capacity(), result.capacity());
        assertEquals(source.plate(), result.plate());
        assertEquals(source.active(), result.active());
        assertEquals(source.vehicleType(), result.vehicleType());
        assertEquals(source.status(), result.status());
    }

    @Test
    void shouldMapVehicleResponse() {
        var source = new VehicleResponse(UUID.randomUUID(), null, UUID.randomUUID(), 40L, "ABC1D23", true, VehicleStatus.OPERATION, VehicleType.BUS, "2026-01-01");
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.capacity(), result.capacity());
        assertEquals(source.plate(), result.plate());
        assertEquals(source.active(), result.active());
        assertEquals(source.vehicleType(), result.vehicleType());
        assertEquals(source.status(), result.status());
    }

    @Test
    void shouldMapFetchVehicleResponse() {
        var source = new FetchVehicleResponse(UUID.randomUUID(), null, UUID.randomUUID(), 40L, "ABC1D23", true, VehicleStatus.OPERATION, VehicleType.BUS, LocalDateTime.of(2026, 1, 1, 8, 0));
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.capacity(), result.capacity());
        assertEquals(source.plate(), result.plate());
        assertEquals(source.active(), result.active());
        assertEquals(source.vehicleType(), result.vehicleType());
        assertEquals(source.status(), result.status());
    }

    @Test
    void shouldMapListVehicleResponse() {
        var source = new ListVehicleResponse(UUID.randomUUID(), null, UUID.randomUUID(), 40L, "ABC1D23", true, VehicleStatus.OPERATION, VehicleType.BUS, LocalDateTime.of(2026, 1, 1, 8, 0));
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.capacity(), result.capacity());
        assertEquals(source.plate(), result.plate());
        assertEquals(source.active(), result.active());
        assertEquals(source.vehicleType(), result.vehicleType());
        assertEquals(source.status(), result.status());
    }

    @Test
    void shouldMapUpdateVehicleResponse() {
        var source = new UpdateVehicleResponse(UUID.randomUUID(), null, UUID.randomUUID(), 40L, "ABC1D23", true, VehicleStatus.OPERATION, VehicleType.BUS, LocalDateTime.of(2026, 1, 1, 8, 0));
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.capacity(), result.capacity());
        assertEquals(source.plate(), result.plate());
        assertEquals(source.active(), result.active());
        assertEquals(source.vehicleType(), result.vehicleType());
        assertEquals(source.status(), result.status());
    }

    @Test
    void shouldReturnNullForNullInputs() {
        assertNull(mapper.map((McpVehicleRequest) null, null));
        assertNull(mapper.map((McpVehicleUpdateRequest) null));
        assertNull(mapper.map((CreateVehicleResponse) null));
        assertNull(mapper.map((VehicleResponse) null));
        assertNull(mapper.map((FetchVehicleResponse) null));
        assertNull(mapper.map((ListVehicleResponse) null));
        assertNull(mapper.map((UpdateVehicleResponse) null));
    }
}
