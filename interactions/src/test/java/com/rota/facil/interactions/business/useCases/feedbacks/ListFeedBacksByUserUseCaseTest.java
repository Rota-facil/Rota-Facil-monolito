package com.rota.facil.interactions.business.useCases.feedbacks;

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

@ExtendWith(MockitoExtension.class)
class ListFeedBacksByUserUseCaseTest {
    @Mock FeedBackRepository feedBackRepository;
    @Mock FeedBackMapper feedBackMapper;
    @InjectMocks ListFeedBacksByUserUseCase useCase;
    @Test void shouldListFeedbacks() {
        var sender = FeedbackFixture.sender();
        var receiver = FeedbackFixture.receiver(sender);
        var entity = FeedbackFixture.entity(sender, receiver);
        when(feedBackRepository.findAllByReceiverIdAndPrefectureId(receiver.getId(), sender.getPrefecture().getId())).thenReturn(List.of(entity));
        when(feedBackMapper.map(entity)).thenReturn(FeedbackFixture.response(entity));
        var result = useCase.execute(sender, receiver.getId());
        assertEquals(1, result.size());
        assertEquals(sender.getEmail(), result.getFirst().senderEmail());
        assertEquals(receiver.getEmail(), result.getFirst().receiverEmail());
        assertEquals(entity.getNote(), result.getFirst().note());
        assertEquals(entity.getFeedback(), result.getFirst().feedback());
        verify(feedBackRepository).findAllByReceiverIdAndPrefectureId(receiver.getId(), sender.getPrefecture().getId());
        verify(feedBackMapper).map(entity);
    }
    @Test void shouldReturnEmptyList() {
        var sender = FeedbackFixture.sender();
        var id = UUID.randomUUID();
        when(feedBackRepository.findAllByReceiverIdAndPrefectureId(id, sender.getPrefecture().getId())).thenReturn(List.of());
        assertTrue(useCase.execute(sender, id).isEmpty());
        verify(feedBackRepository).findAllByReceiverIdAndPrefectureId(id, sender.getPrefecture().getId());
        verifyNoInteractions(feedBackMapper);
    }
}
