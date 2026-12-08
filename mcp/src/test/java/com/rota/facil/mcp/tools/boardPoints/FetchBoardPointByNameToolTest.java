package com.rota.facil.mcp.tools.boardPoints;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.mcp.http.dto.response.boardPoints.*;
import com.rota.facil.mcp.http.mappers.McpBoardPointMapper;
import com.rota.facil.places.business.useCases.boardpoints.FetchBoardPointByNameUseCase;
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
class FetchBoardPointByNameToolTest {
    @Mock private FetchBoardPointByNameUseCase useCase;
    @Mock private FetchAuthenticatedUserPropertiesHelper auth;
    @Mock private McpBoardPointMapper mapper;
    @InjectMocks private FetchBoardPointByNameTool tool;
    @Test void shouldExecuteSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(auth.execute()).thenReturn(user);
        UUID prefecture = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2026, 1, 1, 8, 0);
        BoardPointResponse source = new BoardPointResponse(id, prefecture, "Local", 1.0, 2.0, time);
        McpBoardPointResponse expected = new McpBoardPointResponse(id, prefecture, "Local", 1.0, 2.0);
        when(useCase.execute("Local", user)).thenReturn(source);
        when(mapper.map(source)).thenReturn(expected);
        assertEquals(expected, tool.execute("Local"));
        verify(useCase).execute("Local", user);
        verify(mapper).map(source);
    }
    @Test void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(auth.execute()).thenReturn(user);
        when(useCase.execute("Local", user)).thenThrow(new IllegalStateException("failure"));
        assertThrows(IllegalStateException.class, () -> tool.execute("Local"));
        verifyNoInteractions(mapper);
    }
}
