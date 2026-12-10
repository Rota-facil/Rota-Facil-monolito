package com.rota.facil.messaging.publisher;

import com.rota.facil.messaging.config.*;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronizationUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RabbitEventPublisherTest {
    private final RabbitTemplate template = mock(RabbitTemplate.class);
    private final RabbitEventPublisher publisher = new RabbitEventPublisher(template, 20);
    private final PrefectureDeactivatedEvent event = new PrefectureDeactivatedEvent(UUID.randomUUID());

    @BeforeEach
    void converter() {
        when(template.getMessageConverter()).thenReturn(new RabbitConfig().rabbitMessageConverter());
    }

    @AfterEach
    void cleanTransaction() {
        TransactionSynchronizationManager.clear();
    }

    @Test
    void sendsPersistentIdentifiedMessageAndWaitsForConfirmation() {
        confirms(true);
        publisher.publish(RabbitEventType.PREFECTURE_DEACTIVATED, event);
        var message = ArgumentCaptor.forClass(Message.class);
        verify(template).send(eq(RabbitQueues.EVENTS_EXCHANGE), eq("prefecture.deactivated"), message.capture(), any(CorrelationData.class));
        assertNotNull(UUID.fromString(message.getValue().getMessageProperties().getMessageId()));
        assertEquals(MessageDeliveryMode.PERSISTENT, message.getValue().getMessageProperties().getDeliveryMode());
        assertEquals(1, (int) message.getValue().getMessageProperties().<Integer>getHeader("event-version"));
    }

    @Test
    void waitsForCommitInsteadOfPublishingUncommittedData() {
        transaction();
        confirms(true);
        publisher.publish(RabbitEventType.PREFECTURE_DEACTIVATED, event);
        verify(template, never()).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
        TransactionSynchronizationUtils.triggerAfterCommit();
        verify(template).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
    }

    @Test
    void doesNotPublishOnRollback() {
        transaction();
        publisher.publish(RabbitEventType.PREFECTURE_DEACTIVATED, event);
        TransactionSynchronizationUtils.triggerAfterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
        verify(template, never()).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
    }

    @Test
    void propagatesNegativeConfirmation() {
        confirms(false);
        assertThrows(AmqpException.class, () -> publisher.publish(RabbitEventType.PREFECTURE_DEACTIVATED, event));
    }

    @Test
    void rejectsAnAcknowledgedMessageThatWasNotRouted() {
        doAnswer(call -> {
            CorrelationData correlation = call.getArgument(3);
            correlation.setReturned(new ReturnedMessage(call.getArgument(2), 312, "NO_ROUTE", "exchange", "key"));
            correlation.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(template).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
        assertThrows(AmqpException.class, () -> publisher.publish(RabbitEventType.PREFECTURE_DEACTIVATED, event));
    }

    @Test
    void failsWhenBrokerDoesNotConfirmWithinTimeout() {
        assertThrows(AmqpException.class, () -> publisher.publish(RabbitEventType.PREFECTURE_DEACTIVATED, event));
    }

    private void transaction() {
        TransactionSynchronizationManager.initSynchronization();
        TransactionSynchronizationManager.setActualTransactionActive(true);
    }

    private void confirms(boolean ack) {
        doAnswer(call -> {
            CorrelationData correlation = call.getArgument(3);
            correlation.getFuture().complete(new CorrelationData.Confirm(ack, ack ? null : "rejected"));
            return null;
        }).when(template).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
    }
}
