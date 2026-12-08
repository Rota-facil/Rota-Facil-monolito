package com.rota.facil.mcp.tools.trips;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.journey.business.useCases.trips.CreateTripUseCase;
import com.rota.facil.journey.http.dto.request.trips.*;
import com.rota.facil.journey.http.dto.response.trips.*;
import com.rota.facil.mcp.http.dto.request.trips.*;
import com.rota.facil.mcp.http.dto.response.trips.*;
import com.rota.facil.mcp.http.mappers.McpTripMapper;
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
class CreateTripToolTest {
    @Mock private CreateTripUseCase useCase;
    @Mock private FetchAuthenticatedUserPropertiesHelper auth;
    @Mock private McpTripMapper mapper;
    @InjectMocks private CreateTripTool tool;
    @Test void shouldExecuteSuccessfully() {
        UserEntity user = McpFixture.user();
        when(auth.execute()).thenReturn(user);
        UUID id = UUID.randomUUID();
        LocalDate date = LocalDate.of(2026, 1, 1);
        TripResponse source = new TripResponse(id, "Viagem escolar", null, 12L, 1.0, 2.0, date, null, null, "CREATED", List.of());
        McpTripResponse expected = new McpTripResponse(id, "Viagem escolar", null, 12L, 1.0, 2.0, date, null, null, "CREATED", List.of());
        McpCreateTripRequest input = new McpCreateTripRequest("Viagem escolar", UUID.randomUUID(), UUID.randomUUID());
        CreateTripRequest request = new CreateTripRequest(input.name(), input.routeId(), input.vehicleId());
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
        McpCreateTripRequest input = new McpCreateTripRequest("Viagem escolar", UUID.randomUUID(), UUID.randomUUID());
        CreateTripRequest request = new CreateTripRequest(input.name(), input.routeId(), input.vehicleId());
        when(mapper.map(input)).thenReturn(request);
        when(useCase.execute(user, request)).thenThrow(new IllegalStateException("failure"));
        assertThrows(IllegalStateException.class, () -> tool.execute(input));
        verify(useCase).execute(user, request);
        verify(mapper).map(input);
        verifyNoMoreInteractions(mapper);
    }
}
