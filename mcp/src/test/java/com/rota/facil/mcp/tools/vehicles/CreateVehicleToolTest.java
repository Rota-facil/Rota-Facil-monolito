package com.rota.facil.mcp.tools.vehicles;
import com.rota.facil.files.business.useCases.vehicles.UploadVehiclePhotoUseCase;
import com.rota.facil.mcp.http.dto.request.vehicles.McpVehicleRequest;
import com.rota.facil.mcp.http.dto.response.vehicles.McpVehicleResponse;
import com.rota.facil.mcp.http.mappers.McpVehicleMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.CreateVehicleUseCase;
import com.rota.facil.vehicles.http.dto.request.vehicles.CreateVehicleRequest;
import com.rota.facil.vehicles.http.dto.response.vehicles.CreateVehicleResponse;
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
class CreateVehicleToolTest {
    @Mock CreateVehicleUseCase createVehicleUseCase;
    @Mock UploadVehiclePhotoUseCase uploadVehiclePhotoUseCase;
    @Mock FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    @Mock McpVehicleMapper mcpVehicleMapper;
    @InjectMocks CreateVehicleTool tool;
    @Test
    void shouldDelegateSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var request = new McpVehicleRequest(30L, "ABC1D23", VehicleType.BUS);
        var mapped = new CreateVehicleRequest(id, 30L, "ABC1D23", VehicleType.BUS);
        when(mcpVehicleMapper.map(request, id)).thenReturn(mapped);
        var raw = new CreateVehicleResponse(id, null, UUID.randomUUID(), 30L, "ABC1D23", true, VehicleType.BUS, VehicleStatus.OPERATION, "2026-01-01");
        var expected = new McpVehicleResponse(id, null, raw.prefectureId(), 30L, "ABC1D23", true, VehicleType.BUS, VehicleStatus.OPERATION, "2026-01-01");
        when(createVehicleUseCase.execute(mapped, user)).thenReturn(raw);
        when(mcpVehicleMapper.map(raw)).thenReturn(expected);
        var result = tool.execute(id, request, null);
        assertEquals(id, result.id());
        assertEquals(raw.plate(), result.plate());
        assertEquals(expected, result);
        verify(mcpVehicleMapper).map(raw);
        verify(createVehicleUseCase).execute(mapped, user);
        verifyNoInteractions(uploadVehiclePhotoUseCase);
    }
    @Test
    void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var request = new McpVehicleRequest(30L, "ABC1D23", VehicleType.BUS);
        var mapped = new CreateVehicleRequest(id, 30L, "ABC1D23", VehicleType.BUS);
        when(mcpVehicleMapper.map(request, id)).thenReturn(mapped);
        var failure = new IllegalStateException("operation failed");
        when(createVehicleUseCase.execute(mapped, user)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> tool.execute(id, request, null)));
        verify(createVehicleUseCase).execute(mapped, user);
        verifyNoInteractions(uploadVehiclePhotoUseCase);
    }
    @Test
    void shouldForwardOptionalFiles() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var request = new McpVehicleRequest(30L, "ABC1D23", VehicleType.BUS);
        var mapped = new CreateVehicleRequest(id, 30L, "ABC1D23", VehicleType.BUS);
        when(mcpVehicleMapper.map(request, id)).thenReturn(mapped);
        var raw = new CreateVehicleResponse(id, null, UUID.randomUUID(), 30L, "ABC1D23", true, VehicleType.BUS, VehicleStatus.OPERATION, "2026-01-01");
        var expected = new McpVehicleResponse(id, null, raw.prefectureId(), 30L, "ABC1D23", true, VehicleType.BUS, VehicleStatus.OPERATION, "2026-01-01");
        when(createVehicleUseCase.execute(mapped, user)).thenReturn(raw);
        when(mcpVehicleMapper.map(raw)).thenReturn(expected);
        UUID photoId = UUID.randomUUID();
        var result = tool.execute(id, request, photoId);
        assertEquals(id, result.id());
        assertEquals(raw.plate(), result.plate());
        assertEquals(expected, result);
        verify(mcpVehicleMapper).map(raw);
        verify(createVehicleUseCase).execute(mapped, user);
        verify(uploadVehiclePhotoUseCase).execute(photoId, id, user);
    }
}
