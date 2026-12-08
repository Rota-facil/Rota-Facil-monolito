package com.rota.facil.mcp.tools.routes;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.journey.business.useCases.routes.CreateRouteUseCase;
import com.rota.facil.journey.http.dto.request.routes.*;
import com.rota.facil.journey.http.dto.response.routes.*;
import com.rota.facil.mcp.http.dto.request.routes.*;
import com.rota.facil.mcp.http.dto.response.routes.*;
import com.rota.facil.mcp.http.mappers.McpRouteMapper;
import com.rota.facil.journey.domain.*;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CreateRouteToolTest {
    @Mock private CreateRouteUseCase useCase;
    @Mock private FetchAuthenticatedUserPropertiesHelper auth;
    @Mock private McpRouteMapper mapper;
    @InjectMocks private CreateRouteTool tool;
    @Test void shouldExecuteSuccessfully() {
        UserEntity user = McpFixture.user();
        when(auth.execute()).thenReturn(user);
        UUID id = UUID.randomUUID();
        UUID prefecture = UUID.randomUUID();
        LocalTime going = LocalTime.of(7, 0), back = LocalTime.of(12, 0);
        LocalDateTime created = LocalDateTime.of(2026, 1, 1, 8, 0);
        RouteResponse source = new RouteResponse(id, "Rota escolar", Shift.MORNING, going, back, going.plusHours(1), back.plusHours(1), prefecture, Set.of(DaysOfWeek.MONDAY), created, List.of(), List.of(), List.of());
        McpRouteResponse expected = new McpRouteResponse(id, "Rota escolar", Shift.MORNING, going, back, going.plusHours(1), back.plusHours(1), prefecture, Set.of(DaysOfWeek.MONDAY), created, List.of(), List.of(), List.of());
        McpCreateRouteRequest input = new McpCreateRouteRequest(Shift.MORNING, "Rota escolar", LocalTime.of(7,0), LocalTime.of(12,0), LocalTime.of(8,0), LocalTime.of(13,0), List.of(DaysOfWeek.MONDAY), List.of(UUID.randomUUID()), List.of(), List.of());
        CreateRouteRequest request = new CreateRouteRequest(input.shift(), input.name(), input.going(), input.return_(), input.goingFinish(), input.returnFinish(), input.daysOfWeek(), input.vehicles(), List.of(), List.of());
        when(mapper.map(input)).thenReturn(request);
        when(useCase.execute(user, request)).thenReturn(source);
        when(mapper.map(source)).thenReturn(expected);
        var result = tool.execute(input);
        assertEquals(expected, result);
        assertEquals(id, result.id());
        assertEquals(source.name(), result.name());
        verify(useCase).execute(user, request);
        verify(mapper).map(source);
    }
    @Test void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        when(auth.execute()).thenReturn(user);
        McpCreateRouteRequest input = new McpCreateRouteRequest(Shift.MORNING, "Rota escolar", LocalTime.of(7,0), LocalTime.of(12,0), LocalTime.of(8,0), LocalTime.of(13,0), List.of(DaysOfWeek.MONDAY), List.of(UUID.randomUUID()), List.of(), List.of());
        CreateRouteRequest request = new CreateRouteRequest(input.shift(), input.name(), input.going(), input.return_(), input.goingFinish(), input.returnFinish(), input.daysOfWeek(), input.vehicles(), List.of(), List.of());
        when(mapper.map(input)).thenReturn(request);
        when(useCase.execute(user, request)).thenThrow(new IllegalStateException("failure"));
        assertThrows(IllegalStateException.class, () -> tool.execute(input));
        verify(useCase).execute(user, request);
        verify(mapper).map(input);
        verifyNoMoreInteractions(mapper);
    }
}
