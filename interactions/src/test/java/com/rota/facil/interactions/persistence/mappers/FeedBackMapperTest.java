package com.rota.facil.interactions.persistence.mappers;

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

class FeedBackMapperTest {
    private final FeedBackMapper mapper = org.mapstruct.factory.Mappers.getMapper(FeedBackMapper.class);
    @Test void shouldMapFeedbackFields() {
        var sender = FeedbackFixture.sender();
        var entity = FeedbackFixture.entity(sender, FeedbackFixture.receiver(sender));
        var result = mapper.map(entity);
        assertEquals(entity.getNote(), result.note());
        assertEquals(entity.getFeedback(), result.feedback());
        assertEquals(entity.getCreatedAt(), result.createdAt());
    }
    @Test void shouldReturnNullForNullEntity() {
        assertNull(mapper.map(null));
    }
}
