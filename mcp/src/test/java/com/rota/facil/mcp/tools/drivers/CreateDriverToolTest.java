package com.rota.facil.mcp.tools.drivers;
import com.rota.facil.files.business.useCases.users.admins.UploadCnhForDriverUseCase;
import com.rota.facil.files.business.useCases.users.admins.UploadProfilePicForDriverUseCase;
import com.rota.facil.mcp.http.dto.request.drivers.McpCreateDriverRequest;
import com.rota.facil.mcp.http.dto.response.drivers.McpDriverResponse;
import com.rota.facil.mcp.http.mappers.McpDriverMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.business.useCases.admin.CreateDriverUseCase;
import com.rota.facil.users.http.dto.request.users.CreateDriverRequest;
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
class CreateDriverToolTest {
    @Mock CreateDriverUseCase createDriverUseCase;
    @Mock FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    @Mock UploadProfilePicForDriverUseCase uploadProfilePicForDriverUseCase;
    @Mock UploadCnhForDriverUseCase uploadCnhForDriverUseCase;
    @Mock McpDriverMapper mcpDriverMapper;
    @InjectMocks CreateDriverTool tool;
    @Test
    void shouldDelegateSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var request = new McpCreateDriverRequest("Motorista", "driver@example.test", "12345678900");
        var mapped = new CreateDriverRequest(request.name(), request.email(), request.cpf());
        when(mcpDriverMapper.map(request)).thenReturn(mapped);
        var raw = new UserResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        var expected = new McpDriverResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        when(createDriverUseCase.execute(user, mapped)).thenReturn(raw);
        when(mcpDriverMapper.map(raw)).thenReturn(expected);
        var result = tool.execute(request, null, null);
        assertEquals(id, result.id());
        assertEquals(raw.name(), result.name());
        assertEquals(expected, result);
        verify(mcpDriverMapper).map(raw);
        verify(createDriverUseCase).execute(user, mapped);
        verifyNoInteractions(uploadProfilePicForDriverUseCase, uploadCnhForDriverUseCase);
    }
    @Test
    void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var request = new McpCreateDriverRequest("Motorista", "driver@example.test", "12345678900");
        var mapped = new CreateDriverRequest(request.name(), request.email(), request.cpf());
        when(mcpDriverMapper.map(request)).thenReturn(mapped);
        var failure = new IllegalStateException("operation failed");
        when(createDriverUseCase.execute(user, mapped)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> tool.execute(request, null, null)));
        verify(createDriverUseCase).execute(user, mapped);
        verifyNoInteractions(uploadProfilePicForDriverUseCase, uploadCnhForDriverUseCase);
    }
    @Test
    void shouldForwardOptionalFiles() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var request = new McpCreateDriverRequest("Motorista", "driver@example.test", "12345678900");
        var mapped = new CreateDriverRequest(request.name(), request.email(), request.cpf());
        when(mcpDriverMapper.map(request)).thenReturn(mapped);
        var raw = new UserResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        var expected = new McpDriverResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        when(createDriverUseCase.execute(user, mapped)).thenReturn(raw);
        when(mcpDriverMapper.map(raw)).thenReturn(expected);
        UUID photoId = UUID.randomUUID();
        UUID cnhId = UUID.randomUUID();
        var result = tool.execute(request, photoId, cnhId);
        assertEquals(id, result.id());
        assertEquals(raw.name(), result.name());
        assertEquals(expected, result);
        verify(mcpDriverMapper).map(raw);
        verify(createDriverUseCase).execute(user, mapped);
        verify(uploadProfilePicForDriverUseCase).execute(user, id, photoId);
        verify(uploadCnhForDriverUseCase).execute(user, id, cnhId);
    }
}
