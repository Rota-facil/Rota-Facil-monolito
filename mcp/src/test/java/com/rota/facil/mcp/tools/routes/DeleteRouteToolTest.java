package com.rota.facil.mcp.tools.routes;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.journey.business.useCases.routes.DeactivateRouteUseCase;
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
class DeleteRouteToolTest {
    @Mock private DeactivateRouteUseCase useCase;
    @Mock private FetchAuthenticatedUserPropertiesHelper auth;
    
    @InjectMocks private DeleteRouteTool tool;
    @Test void shouldExecuteSuccessfully() {
        UserEntity user = McpFixture.user();
        when(auth.execute()).thenReturn(user);
        UUID id = UUID.randomUUID();
        tool.execute(id);
        verify(useCase).execute(user, id);
    }
    @Test void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        when(auth.execute()).thenReturn(user);
        UUID id = UUID.randomUUID();
        doThrow(new IllegalStateException("failure")).when(useCase).execute(user, id);
        assertThrows(IllegalStateException.class, () -> tool.execute(id));
        verify(useCase).execute(user, id);
    }
}
