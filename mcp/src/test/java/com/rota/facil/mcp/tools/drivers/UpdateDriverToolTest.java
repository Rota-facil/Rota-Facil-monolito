package com.rota.facil.mcp.tools.drivers;
import com.rota.facil.files.business.useCases.users.admins.UploadCnhForDriverUseCase;
import com.rota.facil.files.business.useCases.users.admins.UploadProfilePicForDriverUseCase;
import com.rota.facil.mcp.http.dto.request.drivers.McpUpdateDriverRequest;
import com.rota.facil.mcp.http.dto.response.drivers.McpDriverResponse;
import com.rota.facil.mcp.http.mappers.McpDriverMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.business.useCases.admin.UpdateDriverUseCase;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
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
class UpdateDriverToolTest {
    @Mock UpdateDriverUseCase updateDriverUseCase;
    @Mock UploadProfilePicForDriverUseCase uploadProfilePicForDriverUseCase;
    @Mock UploadCnhForDriverUseCase uploadCnhForDriverUseCase;
    @Mock FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    @Mock McpDriverMapper mcpDriverMapper;
    @InjectMocks UpdateDriverTool tool;
    @Test
    void shouldDelegateSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var request = new McpUpdateDriverRequest("Motorista", "driver@example.test", "12345678900");
        var mapped = new UpdateAccountRequest(request.name(), request.email(), request.cpf());
        when(mcpDriverMapper.map(request)).thenReturn(mapped);
        var raw = new UserResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        var expected = new McpDriverResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        when(updateDriverUseCase.execute(id, mapped, user)).thenReturn(raw);
        when(mcpDriverMapper.map(raw)).thenReturn(expected);
        var result = tool.execute(id, request, null, null);
        assertEquals(id, result.id());
        assertEquals(raw.name(), result.name());
        assertEquals(expected, result);
        verify(mcpDriverMapper).map(raw);
        verify(updateDriverUseCase).execute(id, mapped, user);
        verifyNoInteractions(uploadProfilePicForDriverUseCase, uploadCnhForDriverUseCase);
    }
    @Test
    void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var request = new McpUpdateDriverRequest("Motorista", "driver@example.test", "12345678900");
        var mapped = new UpdateAccountRequest(request.name(), request.email(), request.cpf());
        when(mcpDriverMapper.map(request)).thenReturn(mapped);
        var failure = new IllegalStateException("operation failed");
        when(updateDriverUseCase.execute(id, mapped, user)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> tool.execute(id, request, null, null)));
        verify(updateDriverUseCase).execute(id, mapped, user);
        verifyNoInteractions(uploadProfilePicForDriverUseCase, uploadCnhForDriverUseCase);
    }
    @Test
    void shouldForwardOptionalFiles() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var request = new McpUpdateDriverRequest("Motorista", "driver@example.test", "12345678900");
        var mapped = new UpdateAccountRequest(request.name(), request.email(), request.cpf());
        when(mcpDriverMapper.map(request)).thenReturn(mapped);
        var raw = new UserResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        var expected = new McpDriverResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        when(updateDriverUseCase.execute(id, mapped, user)).thenReturn(raw);
        when(mcpDriverMapper.map(raw)).thenReturn(expected);
        UUID photoId = UUID.randomUUID();
        UUID cnhId = UUID.randomUUID();
        var result = tool.execute(id, request, photoId, cnhId);
        assertEquals(id, result.id());
        assertEquals(raw.name(), result.name());
        assertEquals(expected, result);
        verify(mcpDriverMapper).map(raw);
        verify(updateDriverUseCase).execute(id, mapped, user);
        verify(uploadProfilePicForDriverUseCase).execute(user, id, photoId);
        verify(uploadCnhForDriverUseCase).execute(user, id, cnhId);
    }
}
