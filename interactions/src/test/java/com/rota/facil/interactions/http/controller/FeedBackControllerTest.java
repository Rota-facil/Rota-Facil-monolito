package com.rota.facil.interactions.http.controller;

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
import com.rota.facil.interactions.business.useCases.feedbacks.*;

@ExtendWith(MockitoExtension.class)
class FeedBackControllerTest {
    @Mock SendFeedbackToUserUseCase sendFeedbackToUserUseCase;
    @Mock ListFeedBacksByUserUseCase listFeedBacksByUserUseCase;
    @InjectMocks FeedBackController controller;
    @Test void shouldSendFeedback() {
        var sender = FeedbackFixture.sender();
        var receiver = FeedbackFixture.receiver(sender);
        var request = FeedbackFixture.request(receiver);
        var response = FeedbackFixture.response(FeedbackFixture.entity(sender, receiver));
        when(sendFeedbackToUserUseCase.execute(sender, request)).thenReturn(response);
        var result = controller.sendFeedback(request, sender);
        assertEquals(201, result.getStatusCode().value());
        assertEquals(request.note(), result.getBody().note());
        assertEquals(request.feedback(), result.getBody().feedback());
        assertEquals(receiver.getEmail(), result.getBody().receiverEmail());
        verify(sendFeedbackToUserUseCase).execute(sender, request);
    }
    @Test void shouldListFeedbacks() {
        var sender = FeedbackFixture.sender();
        var receiver = FeedbackFixture.receiver(sender);
        var response = FeedbackFixture.response(FeedbackFixture.entity(sender, receiver));
        when(listFeedBacksByUserUseCase.execute(sender, receiver.getId())).thenReturn(List.of(response));
        var result = controller.listFeedBacks(sender, receiver.getId());
        assertEquals(200, result.getStatusCode().value());
        assertEquals(List.of(response), result.getBody());
        verify(listFeedBacksByUserUseCase).execute(sender, receiver.getId());
    }
}
