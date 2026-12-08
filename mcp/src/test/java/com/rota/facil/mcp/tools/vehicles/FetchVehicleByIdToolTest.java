package com.rota.facil.mcp.tools.vehicles;
import com.rota.facil.mcp.http.dto.response.vehicles.McpVehicleResponse;
import com.rota.facil.mcp.http.mappers.McpVehicleMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.FetchVehicleUseCase;
import java.util.UUID;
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
class FetchVehicleByIdToolTest {
    @Mock FetchVehicleUseCase fetchVehicleUseCase;
    @Mock FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    @Mock McpVehicleMapper mcpVehicleMapper;
    @InjectMocks FetchVehicleByIdTool tool;
    @Test
    void shouldDelegateSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var raw = new FetchVehicleResponse(id, null, UUID.randomUUID(), 30L, "ABC1D23", true, VehicleStatus.OPERATION, VehicleType.BUS, LocalDateTime.of(2026, 1, 1, 0, 0));
        var expected = new McpVehicleResponse(id, null, raw.prefectureId(), 30L, "ABC1D23", true, VehicleType.BUS, VehicleStatus.OPERATION, "2026-01-01");
        when(fetchVehicleUseCase.execute(id, user)).thenReturn(raw);
        when(mcpVehicleMapper.map(raw)).thenReturn(expected);
        var result = tool.execute(id);
        assertEquals(id, result.id());
        assertEquals(raw.plate(), result.plate());
        assertEquals(expected, result);
        verify(mcpVehicleMapper).map(raw);
        verify(fetchVehicleUseCase).execute(id, user);
    }
    @Test
    void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var failure = new IllegalStateException("operation failed");
        when(fetchVehicleUseCase.execute(id, user)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> tool.execute(id)));
        verify(fetchVehicleUseCase).execute(id, user);
    }
}
