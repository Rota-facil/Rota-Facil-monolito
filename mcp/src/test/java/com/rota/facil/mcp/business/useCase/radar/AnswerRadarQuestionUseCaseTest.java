package com.rota.facil.mcp.business.useCase.radar;
import com.rota.facil.client.http.controllers.IntelligenceHttpClient;
import com.rota.facil.client.http.dto.request.intelligence.*;
import com.rota.facil.client.http.dto.response.intelligence.RadarAgentResponse;
import com.rota.facil.files.business.useCases.GenericUploadFileUseCase;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import com.rota.facil.security.business.helpers.FindUserTokenByUserIdHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class AnswerRadarQuestionUseCaseTest {
    @Mock FindUserTokenByUserIdHelper findUserTokenByUserIdHelper;
    @Mock GenericUploadFileUseCase genericUploadFileUseCase;
    @Mock IntelligenceHttpClient intelligenceHttpClient;
    @InjectMocks AnswerRadarQuestionUseCase useCase;
    @Test void shouldAnswerWithoutFiles() {
        var user = McpFixture.user();
        when(findUserTokenByUserIdHelper.execute(user.getId())).thenReturn(McpFixture.token());
        var expected = new RadarAgentRequest("Rotas?", null, List.of(), "test-token");
        when(intelligenceHttpClient.askRadarAgent(expected)).thenReturn(new RadarAgentResponse("r1", "Resposta"));
        var result = useCase.execute(user, new RadarQuestionRequest(null, "Rotas?"), null);
        assertEquals("r1", result.id());
        assertEquals("Resposta", result.answer());
        verify(findUserTokenByUserIdHelper).execute(user.getId());
        verify(intelligenceHttpClient).askRadarAgent(expected);
        verifyNoInteractions(genericUploadFileUseCase);
    }
    @Test void shouldUploadAndForwardFileMetadata() {
        var user = McpFixture.user();
        var file = McpFixture.file();
        var multipart = new MockMultipartFile("files", "relatorio.pdf", "application/pdf", new byte[]{1});
        when(findUserTokenByUserIdHelper.execute(user.getId())).thenReturn(McpFixture.token());
        when(genericUploadFileUseCase.execute(multipart, user)).thenReturn(file);
        var expected = new RadarAgentRequest("Analise", null, List.of(new RadarAgentFileRequest(file.getId(), file.getOriginalFilename())), "test-token");
        when(intelligenceHttpClient.askRadarAgent(expected)).thenReturn(new RadarAgentResponse("r2", "Analise pronta"));
        var result = useCase.execute(user, new RadarQuestionRequest(null, "Analise"), List.of(multipart));
        assertEquals("r2", result.id());
        assertEquals("Analise pronta", result.answer());
        verify(genericUploadFileUseCase).execute(multipart, user);
        verify(intelligenceHttpClient).askRadarAgent(expected);
    }
    @Test void shouldPropagateTokenFailureWithoutCallingAgent() {
        var user = McpFixture.user();
        var failure = new IllegalStateException("Token unavailable");
        when(findUserTokenByUserIdHelper.execute(user.getId())).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> useCase.execute(user, new RadarQuestionRequest(null, "Rotas?"), List.of())));
        verifyNoInteractions(genericUploadFileUseCase, intelligenceHttpClient);
    }
    @Test void shouldPropagateAgentFailure() {
        var user = McpFixture.user();
        when(findUserTokenByUserIdHelper.execute(user.getId())).thenReturn(McpFixture.token());
        var expected = new RadarAgentRequest("Rotas?", null, List.of(), "test-token");
        var failure = new IllegalStateException("Agent unavailable");
        when(intelligenceHttpClient.askRadarAgent(expected)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> useCase.execute(user, new RadarQuestionRequest(null, "Rotas?"), List.of())));
        verify(intelligenceHttpClient).askRadarAgent(expected);
    }
}
