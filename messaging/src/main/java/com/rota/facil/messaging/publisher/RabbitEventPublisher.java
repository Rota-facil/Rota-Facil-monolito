package com.rota.facil.messaging.publisher;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.config.RabbitQueues;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class RabbitEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(RabbitEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;
    private final long confirmTimeoutMs;

    public RabbitEventPublisher(RabbitTemplate rabbitTemplate,
                                @Value("${app.messaging.confirm-timeout-ms:5000}") long confirmTimeoutMs) {
        this.rabbitTemplate = rabbitTemplate;
        this.confirmTimeoutMs = confirmTimeoutMs;
    }

    public void publish(RabbitEventType type, Object event) {
        if (!type.payloadType().isInstance(event)) throw new IllegalArgumentException("Event does not match routing contract");
        var properties = new MessageProperties();
        properties.setMessageId(UUID.randomUUID().toString());
        properties.setTimestamp(new Date());
        properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        properties.setHeader("event-version", 1);
        properties.setHeader("event-type", type.routingKey());
        // Snapshot the JSON payload while the business transaction is still active.
        Message message = rabbitTemplate.getMessageConverter().toMessage(event, properties);
        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(type, message);
                }
            });
        } else {
            send(type, message);
        }
    }

    private void send(RabbitEventType type, Message message) {
        var correlation = new CorrelationData(message.getMessageProperties().getMessageId());
        boolean accepted = false;
        try {
            rabbitTemplate.send(RabbitQueues.EVENTS_EXCHANGE, type.routingKey(), message, correlation);
            var confirm = correlation.getFuture().get(confirmTimeoutMs, TimeUnit.MILLISECONDS);
            if (!confirm.ack() || correlation.getReturned() != null) {
                throw new AmqpException("RabbitMQ did not accept/route event " + correlation.getId()
                        + " of type " + type.routingKey());
            }
            accepted = true;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AmqpException("RabbitMQ publication interrupted: " + correlation.getId(), exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new AmqpException("RabbitMQ publication not confirmed: " + correlation.getId(), exception);
        } finally {
            if (!accepted) log.error("RabbitMQ publication failed: eventId={}, type={}. Business data may already be committed; reconcile this event.",
                    correlation.getId(), type.routingKey());
        }
    }
}
