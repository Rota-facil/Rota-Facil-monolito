package com.rota.facil.mcp.tools.drivers;
import com.rota.facil.mcp.http.dto.response.drivers.McpDriverResponse;
import com.rota.facil.mcp.http.mappers.McpDriverMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.business.useCases.admin.ListDriversUseCase;
import com.rota.facil.users.persistence.entities.UserEntity;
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
class ListDriversToolTest {
    @Mock ListDriversUseCase listDriversUseCase;
    @Mock FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    @Mock McpDriverMapper mcpDriverMapper;
    @InjectMocks ListDriversTool tool;
    @Test
    void shouldDelegateSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var raw = new UserResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        var expected = new McpDriverResponse(id, null, "Motorista", "driver@example.test", "12345678900", "ACTIVE", true, 0L, 0L, 0.0, Role.DRIVER, LocalDateTime.of(2026, 1, 1, 0, 0));
        when(listDriversUseCase.execute(user)).thenReturn(List.of(raw));
        when(mcpDriverMapper.map(raw)).thenReturn(expected);
        var result = tool.execute();
        assertEquals(1, result.size());
        assertEquals(id, result.getFirst().id());
        assertEquals(raw.name(), result.getFirst().name());
        assertEquals(expected, result.getFirst());
        verify(mcpDriverMapper).map(raw);
        verify(listDriversUseCase).execute(user);
    }
    @Test
    void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(fetchAuthenticatedUserPropertiesHelper.execute()).thenReturn(user);
        var failure = new IllegalStateException("operation failed");
        when(listDriversUseCase.execute(user)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> tool.execute()));
        verify(listDriversUseCase).execute(user);
    }
}
