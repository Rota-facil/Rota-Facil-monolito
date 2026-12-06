package com.rota.facil.interactions.http.exceptions;

import com.rota.facil.interactions.fixture.FeedbackFixture;
import com.rota.facil.interactions.persistence.entities.*;
import com.rota.facil.interactions.persistence.mappers.FeedBackMapper;
import com.rota.facil.interactions.http.dto.request.feedbacks.SendFeedBackRequest;
import com.rota.facil.interactions.http.dto.response.feedbacks.FeedBackResponse;
import com.rota.facil.interactions.http.exceptions.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {
    @Mock HttpServletRequest request;
    @InjectMocks GlobalExceptionHandler handler;
    @Test void shouldHandleSelfEvaluation() {
        when(request.getRequestURI()).thenReturn("/feedbacks");
        var ex = new EvaluateYourSelfException();
        var result = handler.evaluateYourSelfException(request, ex);
        assertEquals(400, result.getStatusCode().value());
        var body = (Map<?, ?>) result.getBody();
        assertEquals(400, body.get("status"));
        assertEquals("/feedbacks", body.get("path"));
        assertEquals(ex.getMessage(), body.get("message"));
    }
    @Test void shouldHandleSameRoleEvaluation() {
        when(request.getRequestURI()).thenReturn("/feedbacks");
        var ex = new EvaluationSameRoleException("Papéis iguais");
        var result = handler.evaluationSameRoleException(request, ex);
        assertEquals(400, result.getStatusCode().value());
        var body = (Map<?, ?>) result.getBody();
        assertEquals(400, body.get("status"));
        assertEquals("/feedbacks", body.get("path"));
        assertEquals(ex.getMessage(), body.get("message"));
    }
}
