package com.rota.facil.mcp.tools.institutions;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.mcp.http.dto.response.institutions.*;
import com.rota.facil.mcp.http.mappers.McpInstitutionMapper;
import com.rota.facil.places.business.useCases.institutions.CreateInstitutionUseCase;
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
import com.rota.facil.files.business.useCases.institutions.UploadInstitutionPhotoUseCase;
import com.rota.facil.mcp.http.dto.request.institutions.*;
@ExtendWith(MockitoExtension.class)
class CreateInstitutionToolTest {
    @Mock private CreateInstitutionUseCase useCase;
    @Mock private FetchAuthenticatedUserPropertiesHelper auth;
    @Mock private McpInstitutionMapper mapper;
    @Mock private UploadInstitutionPhotoUseCase photoUseCase;
    @InjectMocks private CreateInstitutionTool tool;
    @Test void shouldForwardPhoto() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(auth.execute()).thenReturn(user);
        UUID prefecture = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2026, 1, 1, 8, 0);
        InstitutionResponse source = new InstitutionResponse(id, prefecture, "Local", 1.0, 2.0, time);
        McpInstitutionResponse expected = new McpInstitutionResponse(id, prefecture, "Local", 1.0, 2.0, time);
        McpInstitutionRequest request = new McpInstitutionRequest("Local", 1.0, 2.0);
        CreateInstitutionRequest mapped = new CreateInstitutionRequest("Local", 1.0, 2.0);
        when(mapper.map(request)).thenReturn(mapped);
        CreateInstitutionResponse created = new CreateInstitutionResponse(id, prefecture, "Local", 1.0, 2.0);
        when(useCase.execute(mapped, user)).thenReturn(created);
        when(mapper.map(created)).thenReturn(expected);
        UUID photo = UUID.randomUUID();
        assertEquals(expected, tool.execute(request, photo));
        verify(photoUseCase).execute(photo, id, user);
    }
    @Test void shouldExecuteSuccessfully() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(auth.execute()).thenReturn(user);
        UUID prefecture = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2026, 1, 1, 8, 0);
        InstitutionResponse source = new InstitutionResponse(id, prefecture, "Local", 1.0, 2.0, time);
        McpInstitutionResponse expected = new McpInstitutionResponse(id, prefecture, "Local", 1.0, 2.0, time);
        McpInstitutionRequest request = new McpInstitutionRequest("Local", 1.0, 2.0);
        CreateInstitutionRequest mapped = new CreateInstitutionRequest("Local", 1.0, 2.0);
        when(mapper.map(request)).thenReturn(mapped);
        CreateInstitutionResponse created = new CreateInstitutionResponse(id, prefecture, "Local", 1.0, 2.0);
        when(useCase.execute(mapped, user)).thenReturn(created);
        when(mapper.map(created)).thenReturn(expected);
        assertEquals(expected, tool.execute(request, null));
        verify(useCase).execute(mapped, user);
        verifyNoInteractions(photoUseCase);
    }
    @Test void shouldPropagateFailure() {
        UserEntity user = McpFixture.user();
        UUID id = UUID.randomUUID();
        when(auth.execute()).thenReturn(user);
        UUID prefecture = UUID.randomUUID();
        LocalDateTime time = LocalDateTime.of(2026, 1, 1, 8, 0);
        InstitutionResponse source = new InstitutionResponse(id, prefecture, "Local", 1.0, 2.0, time);
        McpInstitutionResponse expected = new McpInstitutionResponse(id, prefecture, "Local", 1.0, 2.0, time);
        McpInstitutionRequest request = new McpInstitutionRequest("Local", 1.0, 2.0);
        CreateInstitutionRequest mapped = new CreateInstitutionRequest("Local", 1.0, 2.0);
        when(mapper.map(request)).thenReturn(mapped);
        CreateInstitutionResponse created = new CreateInstitutionResponse(id, prefecture, "Local", 1.0, 2.0);
        when(useCase.execute(mapped, user)).thenThrow(new IllegalStateException("failure"));
        assertThrows(IllegalStateException.class, () -> tool.execute(request, null));
        verifyNoInteractions(photoUseCase);
    }
}
