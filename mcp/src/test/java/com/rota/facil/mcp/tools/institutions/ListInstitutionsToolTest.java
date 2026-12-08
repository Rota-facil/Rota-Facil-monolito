package com.rota.facil.mcp.tools.institutions;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.mcp.http.dto.response.institutions.*;
import com.rota.facil.mcp.http.mappers.McpInstitutionMapper;
import com.rota.facil.places.business.useCases.institutions.ListInstitutionsUseCase;
import com.rota.facil.places.http.dto.response.institutions.*;
import com.rota.facil.places.http.dto.request.institutions.*;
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
class ListInstitutionsToolTest {
    @Mock private ListInstitutionsUseCase useCase;
    @Mock private FetchAuthenticatedUserPropertiesHelper auth;
    @Mock private McpInstitutionMapper mapper;
    @InjectMocks private ListInstitutionsTool tool;
    @Test void shouldExecuteSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(auth.execute()).thenReturn(user);
        UUID prefecture = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2026, 1, 1, 8, 0);
        InstitutionResponse source = new InstitutionResponse(id, prefecture, "Local", 1.0, 2.0, time);
        McpInstitutionResponse expected = new McpInstitutionResponse(id, prefecture, "Local", 1.0, 2.0, time);
        PageRequest page = PageRequest.of(0, 10);
        when(useCase.execute(page, user)).thenReturn(new PageImpl<>(List.of(source), page, 1));
        when(mapper.map(source)).thenReturn(expected);
        var result = tool.execute(null, null);
        assertEquals(List.of(expected), result.getContent());
        assertEquals(10, result.getSize());
        verify(useCase).execute(page, user);
    }
    @Test void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(auth.execute()).thenReturn(user);
        when(useCase.execute(PageRequest.of(2, 5), user)).thenThrow(new IllegalStateException("failure"));
        assertThrows(IllegalStateException.class, () -> tool.execute(2, 5));
        verifyNoInteractions(mapper);
    }
}
