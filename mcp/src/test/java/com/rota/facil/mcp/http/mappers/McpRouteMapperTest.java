package com.rota.facil.mcp.http.mappers;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.mcp.http.dto.request.routes.*;
import com.rota.facil.journey.http.dto.request.routes.*;
import com.rota.facil.journey.http.dto.response.routes.RouteResponse;
import com.rota.facil.journey.domain.*;

class McpRouteMapperTest {
    private final McpRouteMapper mapper = Mappers.getMapper(McpRouteMapper.class);

    @Test
    void shouldMapCreateRequest() {
        var start = LocalTime.of(7, 0);
        var end = LocalTime.of(12, 0);
        var point = new McpCreateBoardPointRouteRequest(UUID.randomUUID(), start, end);
        var institution = new McpCreateInstitutionRouteRequest(UUID.randomUUID(), start, end);
        var source = new McpCreateRouteRequest(Shift.MORNING, "Rota", start, end, start.plusHours(1), end.plusHours(1), List.of(DaysOfWeek.MONDAY), List.of(UUID.randomUUID()), List.of(institution), List.of(point));
        var expected = new CreateRouteRequest(source.shift(), source.name(), source.going(), source.return_(), source.goingFinish(), source.returnFinish(), source.daysOfWeek(), source.vehicles(), List.of(new CreateInstitutionRouteRequest(institution.institutionId(), start, end)), List.of(new CreateBoardPointRouteRequest(point.boardPointId(), start, end)));
        assertEquals(expected, mapper.map(source));
    }

    @Test
    void shouldMapBoardPoint() {
        var source = new McpCreateBoardPointRouteRequest(UUID.randomUUID(), LocalTime.of(7, 0), LocalTime.of(12, 0));
        assertEquals(new CreateBoardPointRouteRequest(source.boardPointId(), source.boardTimeGoing(), source.boardTimeFinish()), mapper.map(source));
    }

    @Test
    void shouldMapInstitution() {
        var source = new McpCreateInstitutionRouteRequest(UUID.randomUUID(), LocalTime.of(7, 0), LocalTime.of(12, 0));
        assertEquals(new CreateInstitutionRouteRequest(source.institutionId(), source.institutionGoing(), source.institutionFinish()), mapper.map(source));
    }

    @Test
    void shouldMapResponse() {
        var source = new RouteResponse(UUID.randomUUID(), "Rota", Shift.MORNING, LocalTime.of(7, 0), LocalTime.of(12, 0), LocalTime.of(8, 0), LocalTime.of(13, 0), UUID.randomUUID(), Set.of(DaysOfWeek.MONDAY), LocalDateTime.of(2026, 1, 1, 8, 0), List.of(), List.of(), List.of());
        var result = mapper.map(source);
        assertEquals(source.id(), result.id());
        assertEquals(source.name(), result.name());
        assertEquals(source.shift(), result.shift());
        assertEquals(source.going(), result.going());
        assertEquals(source.return_(), result.return_());
        assertEquals(source.goingFinish(), result.goingFinish());
        assertEquals(source.returnFinish(), result.returnFinish());
        assertEquals(source.prefectureId(), result.prefectureId());
        assertEquals(source.daysOfWeek(), result.daysOfWeek());
        assertEquals(source.createdAt(), result.createdAt());
        assertEquals(source.vehicles(), result.vehicles());
        assertEquals(source.institutions(), result.institutions());
        assertEquals(source.boardPoints(), result.boardPoints());
    }

    @Test
    void shouldReturnNullForNullInputs() {
        assertNull(mapper.map((McpCreateRouteRequest) null));
        assertNull(mapper.map((McpCreateBoardPointRouteRequest) null));
        assertNull(mapper.map((McpCreateInstitutionRouteRequest) null));
        assertNull(mapper.map((RouteResponse) null));
    }
}
