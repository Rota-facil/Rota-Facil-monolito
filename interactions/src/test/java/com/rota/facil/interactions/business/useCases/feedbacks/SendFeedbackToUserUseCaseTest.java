package com.rota.facil.interactions.business.useCases.feedbacks;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SendFeedbackToUserUseCaseTest {
    @Mock UserRepository userRepository;
    @Mock FeedBackRepository feedBackRepository;
    @Mock FeedBackMapper feedBackMapper;
    @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
    @InjectMocks SendFeedbackToUserUseCase useCase;

    @Test void shouldSendFeedbackAndUpdateScore() {
        var sender = FeedbackFixture.sender();
        var receiver = FeedbackFixture.receiver(sender);
        var request = FeedbackFixture.request(receiver);
        var saved = FeedbackFixture.entity(sender, receiver);
        var response = FeedbackFixture.response(saved);
        when(userRepository.findByIdAndPrefectureIdActive(receiver.getId(), sender.getPrefecture().getId())).thenReturn(Optional.of(receiver));
        when(feedBackRepository.save(any(FeedBackEntity.class))).thenReturn(saved);
        when(feedBackRepository.calculateMediaOfReceiverByUserId(receiver.getId())).thenReturn(4.5);
        when(feedBackMapper.map(saved)).thenReturn(response);
        var result = useCase.execute(sender, request);
        assertEquals(sender.getEmail(), result.senderEmail());
        assertEquals(receiver.getEmail(), result.receiverEmail());
        assertEquals(request.note(), result.note());
        assertEquals(request.feedback(), result.feedback());
        assertEquals(saved.getCreatedAt(), result.createdAt());
        assertEquals(4.5, receiver.getScore());
        var captor = ArgumentCaptor.forClass(FeedBackEntity.class);
        verify(feedBackRepository).save(captor.capture());
        assertSame(sender, captor.getValue().getSender());
        assertSame(receiver, captor.getValue().getReceiver());
        assertEquals(request.note(), captor.getValue().getNote());
        assertEquals(request.feedback(), captor.getValue().getFeedback());
        verify(userRepository).save(receiver);
        verify(feedBackRepository).calculateMediaOfReceiverByUserId(receiver.getId());
        verify(feedBackMapper).map(saved);
        var event = ArgumentCaptor.forClass(AuditEventRequestedEvent.class);
        verify(auditEventRequestedEventSend).execute(event.capture());
        assertEquals("FEEDBACK_SENT", event.getValue().action());
        assertEquals(saved.getId(), event.getValue().resourceId());
        assertEquals(sender.getId(), event.getValue().actorId());
        assertEquals(receiver.getId(), event.getValue().afterData().get("receiverId"));
    }
    @Test void shouldRejectSelfEvaluation() {
        var sender = FeedbackFixture.sender();
        assertThrows(EvaluateYourSelfException.class, () -> useCase.execute(sender, FeedbackFixture.request(sender)));
        verifyNoInteractions(userRepository, feedBackRepository, feedBackMapper, auditEventRequestedEventSend);
    }
    @Test void shouldRejectMissingReceiver() {
        var sender = FeedbackFixture.sender();
        var receiver = FeedbackFixture.receiver(sender);
        when(userRepository.findByIdAndPrefectureIdActive(receiver.getId(), sender.getPrefecture().getId())).thenReturn(Optional.empty());
        assertThrows(UserNotFoundExceptions.class, () -> useCase.execute(sender, FeedbackFixture.request(receiver)));
        verifyNoInteractions(feedBackRepository, feedBackMapper, auditEventRequestedEventSend);
        verify(userRepository, never()).save(any());
    }
    @Test void shouldRejectSameRole() {
        var sender = FeedbackFixture.sender();
        var receiver = FeedbackFixture.receiver(sender);
        receiver.setRole(sender.getRole());
        when(userRepository.findByIdAndPrefectureIdActive(receiver.getId(), sender.getPrefecture().getId())).thenReturn(Optional.of(receiver));
        assertThrows(EvaluationSameRoleException.class, () -> useCase.execute(sender, FeedbackFixture.request(receiver)));
        verifyNoInteractions(feedBackRepository, feedBackMapper, auditEventRequestedEventSend);
        verify(userRepository, never()).save(any());
    }
}
