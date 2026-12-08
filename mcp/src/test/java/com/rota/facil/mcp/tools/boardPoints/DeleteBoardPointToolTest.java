package com.rota.facil.mcp.tools.boardPoints;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.mcp.http.dto.response.boardPoints.*;
import com.rota.facil.mcp.http.mappers.McpBoardPointMapper;
import com.rota.facil.places.business.useCases.boardpoints.DeleteBoardPointUseCase;
import com.rota.facil.places.http.dto.response.boardpoints.*;
import com.rota.facil.places.http.dto.request.boardpoints.*;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import java.util.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class DeleteBoardPointToolTest {
    @Mock private DeleteBoardPointUseCase useCase;
    @Mock private FetchAuthenticatedUserPropertiesHelper auth;
    @InjectMocks private DeleteBoardPointTool tool;
    @Test void shouldExecuteSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(auth.execute()).thenReturn(user);
        tool.execute(id);
        verify(useCase).execute(id, user);
    }
    @Test void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(auth.execute()).thenReturn(user);
        doThrow(new IllegalStateException("failure")).when(useCase).execute(id, user);
        assertThrows(IllegalStateException.class, () -> tool.execute(id));
    }
}
