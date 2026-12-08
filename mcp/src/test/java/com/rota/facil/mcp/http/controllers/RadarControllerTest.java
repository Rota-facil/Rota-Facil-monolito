package com.rota.facil.mcp.http.controllers;
import com.rota.facil.mcp.business.useCase.radar.AnswerRadarQuestionUseCase;
import com.rota.facil.mcp.fixture.McpFixture;
import com.rota.facil.mcp.http.dto.request.radar.RadarQuestionRequest;
import com.rota.facil.mcp.http.dto.response.radar.RadarAnswerResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class RadarControllerTest {
    @Mock AnswerRadarQuestionUseCase answerRadarQuestionUseCase;
    @InjectMocks RadarController controller;
    @Test void shouldReturnAnswer() {
        var user = McpFixture.user();
        var request = new RadarQuestionRequest("previous", "Rotas?");
        var answer = new RadarAnswerResponse("r1", "Resposta");
        when(answerRadarQuestionUseCase.execute(user, request, null)).thenReturn(answer);
        var result = controller.ask(user, request, null);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(answer, result.getBody());
        verify(answerRadarQuestionUseCase).execute(user, request, null);
    }
    @Test void shouldPropagateUseCaseFailure() {
        var user = McpFixture.user();
        var request = new RadarQuestionRequest(null, "Rotas?");
        var failure = new IllegalStateException("Agent unavailable");
        when(answerRadarQuestionUseCase.execute(user, request, null)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> controller.ask(user, request, null)));
        verify(answerRadarQuestionUseCase).execute(user, request, null);
    }
}
