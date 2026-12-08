package com.rota.facil.mcp.tools.vehicles;
import com.rota.facil.mcp.http.dto.response.vehicles.McpVehicleResponse;
import com.rota.facil.mcp.http.mappers.McpVehicleMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.ListVehiclesUseCase;
import java.util.List;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.users.http.dto.request.users.*;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.vehicles.http.dto.request.vehicles.*;
import com.rota.facil.vehicles.http.dto.response.vehicles.*;
import com.rota.facil.vehicles.domain.*;
import com.rota.facil.users.domain.Role;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ListVehiclesToolTest {
    @Mock ListVehiclesUseCase listVehiclesUseCase;
    @Mock FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    @Mock McpVehicleMapper mcpVehicleMapper;
    @InjectMocks ListVehiclesTool tool;
    @Test
    void shouldDelegateSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var raw = new ListVehicleResponse(id, null, UUID.randomUUID(), 30L, "ABC1D23", true, VehicleStatus.OPERATION, VehicleType.BUS, LocalDateTime.of(2026, 1, 1, 0, 0));
        var expected = new McpVehicleResponse(id, null, raw.prefectureId(), 30L, "ABC1D23", true, VehicleType.BUS, VehicleStatus.OPERATION, "2026-01-01");
        when(listVehiclesUseCase.execute(user)).thenReturn(List.of(raw));
        when(mcpVehicleMapper.map(raw)).thenReturn(expected);
        var result = tool.execute();
        assertEquals(1, result.size());
        assertEquals(id, result.getFirst().id());
        assertEquals(raw.plate(), result.getFirst().plate());
        assertEquals(expected, result.getFirst());
        verify(mcpVehicleMapper).map(raw);
        verify(listVehiclesUseCase).execute(user);
    }
    @Test
    void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var failure = new IllegalStateException("operation failed");
        when(listVehiclesUseCase.execute(user)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> tool.execute()));
        verify(listVehiclesUseCase).execute(user);
    }
}
