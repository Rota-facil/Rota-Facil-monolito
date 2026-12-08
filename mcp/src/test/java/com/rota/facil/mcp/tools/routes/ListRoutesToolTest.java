package com.rota.facil.mcp.tools.routes;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.journey.business.useCases.routes.ListRoutesUseCase;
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
class ListRoutesToolTest {
    @Mock private ListRoutesUseCase useCase;
    @Mock private FetchAuthenticatedUserPropertiesHelper auth;
    @Mock private McpRouteMapper mapper;
    @InjectMocks private ListRoutesTool tool;
    @Test void shouldExecuteSuccessfully() {
        UserEntity user = McpFixture.user();
        when(auth.execute()).thenReturn(user);
        UUID id = UUID.randomUUID();
        UUID prefecture = UUID.randomUUID();
        LocalTime going = LocalTime.of(7, 0), back = LocalTime.of(12, 0);
        LocalDateTime created = LocalDateTime.of(2026, 1, 1, 8, 0);
        RouteResponse source = new RouteResponse(id, "Rota escolar", Shift.MORNING, going, back, going.plusHours(1), back.plusHours(1), prefecture, Set.of(DaysOfWeek.MONDAY), created, List.of(), List.of(), List.of());
        McpRouteResponse expected = new McpRouteResponse(id, "Rota escolar", Shift.MORNING, going, back, going.plusHours(1), back.plusHours(1), prefecture, Set.of(DaysOfWeek.MONDAY), created, List.of(), List.of(), List.of());
        PageRequest page = PageRequest.of(0, 10);
        when(useCase.execute(user, page)).thenReturn(new PageImpl<>(List.of(source), page, 1));
        when(mapper.map(source)).thenReturn(expected);
        var result = tool.execute(null, null);
        assertEquals(List.of(expected), result.getContent());
        assertEquals(10, result.getSize());
        assertEquals(id, result.getContent().getFirst().id());
        verify(useCase).execute(user, page);
        verify(mapper).map(source);
    }
    @Test void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        when(auth.execute()).thenReturn(user);
        PageRequest page = PageRequest.of(2, 5);
        when(useCase.execute(user, page)).thenThrow(new IllegalStateException("failure"));
        assertThrows(IllegalStateException.class, () -> tool.execute(2, 5));
        verify(useCase).execute(user, page);
        verifyNoInteractions(mapper);
    }
}
