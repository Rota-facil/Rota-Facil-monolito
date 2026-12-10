package com.rota.facil.messaging.consumer;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Arrays;
import java.util.UUID;

/** Commits the consumer effect and deduplication receipt in the same DB transaction. */
public class RabbitConsumerTransactionInterceptor implements MethodInterceptor {
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public RabbitConsumerTransactionInterceptor(JdbcTemplate jdbc, PlatformTransactionManager manager) {
        this.jdbc = jdbc;
        transaction = new TransactionTemplate(manager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        Message message = Arrays.stream(invocation.getArguments()).filter(Message.class::isInstance)
                .map(Message.class::cast).findFirst()
                .orElseThrow(() -> new AmqpRejectAndDontRequeueException("A single AMQP message is required"));
        var properties = message.getMessageProperties();
        UUID eventId;
        try {
            eventId = UUID.fromString(properties.getMessageId());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new AmqpRejectAndDontRequeueException("A valid event messageId is required");
        }
        String queue = properties.getConsumerQueue();
        if (queue == null || queue.isBlank()) throw new AmqpRejectAndDontRequeueException("Consumer queue is required");
        try {
            return transaction.execute(status -> {
                int inserted = jdbc.update("""
                        INSERT INTO consumed_messages_tb (event_id, consumer_queue)
                        VALUES (?, ?) ON CONFLICT DO NOTHING
                        """, eventId, queue);
                if (inserted == 0) return null;
                try {
                    return invocation.proceed();
                } catch (Throwable failure) {
                    throw new InvocationFailure(failure);
                }
            });
        } catch (InvocationFailure failure) {
            throw failure.getCause();
        }
    }

    private static final class InvocationFailure extends RuntimeException {
        private InvocationFailure(Throwable cause) {
            super(cause);
        }
    }
}
