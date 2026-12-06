package com.rota.facil.interactions.persistence.entities;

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

class FeedBackEntityTest {
    @Test void shouldPreserveFeedbackData() {
        var sender = FeedbackFixture.sender();
        var receiver = FeedbackFixture.receiver(sender);
        var entity = FeedbackFixture.entity(sender, receiver);
        assertSame(sender, entity.getSender());
        assertSame(receiver, entity.getReceiver());
        assertEquals(4.0, entity.getNote());
        assertEquals("Bom atendimento", entity.getFeedback());
    }
    @Test void shouldInitializeCreationDate() {
        var before = java.time.LocalDateTime.now();
        var entity = FeedBackEntity.builder().build();
        var after = java.time.LocalDateTime.now();
        assertFalse(entity.getCreatedAt().isBefore(before));
        assertFalse(entity.getCreatedAt().isAfter(after));
    }
}
