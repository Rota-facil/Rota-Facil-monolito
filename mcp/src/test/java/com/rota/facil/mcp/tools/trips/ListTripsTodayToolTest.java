package com.rota.facil.mcp.tools.trips;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.journey.business.useCases.trips.ListTripsTodayUseCase;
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
class ListTripsTodayToolTest {
    @Mock private ListTripsTodayUseCase useCase;
    @Mock private FetchAuthenticatedUserPropertiesHelper auth;
    @Mock private McpTripMapper mapper;
    @InjectMocks private ListTripsTodayTool tool;
    @Test void shouldExecuteSuccessfully() {
        UserEntity user = McpFixture.user();
        when(auth.execute()).thenReturn(user);
        UUID id = UUID.randomUUID();
        LocalDate date = LocalDate.of(2026, 1, 1);
        TripResponse source = new TripResponse(id, "Viagem escolar", null, 12L, 1.0, 2.0, date, null, null, "CREATED", List.of());
        McpTripResponse expected = new McpTripResponse(id, "Viagem escolar", null, 12L, 1.0, 2.0, date, null, null, "CREATED", List.of());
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
