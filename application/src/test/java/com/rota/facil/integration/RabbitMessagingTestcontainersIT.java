package com.rota.facil.integration;

import com.rota.facil.messaging.send.CreateDefaultAdminUserEventSend;
import com.rota.facil.messaging.send.PrefectureDeactivatedEventSend;
import com.rota.facil.messaging.send.TripStartedNotificationEventSend;

import com.rota.facil.audit.spring.events.AuditEventRequestedListener;
import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.config.RabbitQueues;
import com.rota.facil.messaging.events.internal.*;
import com.rota.facil.notification.listeners.TripNotificationListener;
import com.rota.facil.prefectures.business.useCases.prefectures.DeletePrefectureUseCase;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSendException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RabbitMessagingTestcontainersIT extends InfrastructureIntegrationSupport {
    @Autowired RabbitTemplate rabbit;
    @Autowired PlatformTransactionManager transactionManager;
    @Autowired PrefectureDeactivatedEventSend deactivateSend;
    @Autowired CreateDefaultAdminUserEventSend adminSend;
    @Autowired TripStartedNotificationEventSend notificationSend;
    @Autowired DeletePrefectureUseCase deactivate;
    @MockitoSpyBean AuditEventRequestedListener auditListener;
    @MockitoSpyBean TripNotificationListener notificationListener;

    @Test
    void committedDeactivationReachesAllFourDomainsAndBlocksTenantAccess() throws Exception {
        var tenant = tenant();
        var resources = resources(tenant);
        var route = postJson("/routes", tenant.admin().token(), routeRequest(resources, "Rota Rabbit", List.of()));
        stopConsumers();
        deactivate.execute(tenant.id(), new com.rota.facil.messaging.audit.AuditActor(tenant.admin().id(), "Conta ADMIN", tenant.admin().email(), "ADMIN"));
        assertTrue(jdbc.queryForObject("SELECT active FROM users_tb WHERE user_id = ?", Boolean.class, tenant.admin().id()));
        mvc.perform(get("/users/me").header("Authorization", "Bearer " + tenant.admin().token()))
                .andExpect(status().isUnauthorized());
        listeners.start();

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertFalse(jdbc.queryForObject("SELECT active FROM users_tb WHERE user_id = ?", Boolean.class, tenant.admin().id()));
            assertFalse(jdbc.queryForObject("SELECT active FROM vehicles_tb WHERE vehicle_id = ?", Boolean.class, resources.vehicleId()));
            assertFalse(jdbc.queryForObject("SELECT active FROM institutions_tb WHERE institution_id = ?", Boolean.class, resources.institutionId()));
            assertFalse(jdbc.queryForObject("SELECT active FROM board_points_tb WHERE board_point_id = ?", Boolean.class, resources.pointId()));
            assertFalse(jdbc.queryForObject("SELECT active FROM routes_tb WHERE route_id = ?", Boolean.class, UUID.fromString(route.get("id").asString())));
            assertEquals(4, jdbc.queryForObject("SELECT count(*) FROM consumed_messages_tb WHERE consumer_queue LIKE '%.prefecture.deactivated'", Integer.class));
            assertEquals(1, jdbc.queryForObject("SELECT count(DISTINCT event_id) FROM consumed_messages_tb WHERE consumer_queue LIKE '%.prefecture.deactivated'", Integer.class));
        });
    }

    @Test
    void rollbackDoesNotPublishAndCommittedEventsWaitDurablyForConsumers() throws Exception {
        var tenant = tenant();
        stopConsumers();
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            deactivateSend.execute(new PrefectureDeactivatedEvent(tenant.id()));
            status.setRollbackOnly();
        });
        assertEquals(0, queueSize(RabbitQueues.USERS_PREFECTURE_DEACTIVATED));
        new TransactionTemplate(transactionManager).executeWithoutResult(status ->
                deactivateSend.execute(new PrefectureDeactivatedEvent(tenant.id())));
        for (var queue : List.of(RabbitQueues.USERS_PREFECTURE_DEACTIVATED, RabbitQueues.PLACES_PREFECTURE_DEACTIVATED,
                RabbitQueues.VEHICLES_PREFECTURE_DEACTIVATED, RabbitQueues.JOURNEY_PREFECTURE_DEACTIVATED)) {
            assertEquals(1, queueSize(queue));
        }
        listeners.start();
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> assertEquals(4,
                jdbc.queryForObject("SELECT count(*) FROM consumed_messages_tb", Integer.class)));
    }

    @Test
    void redeliveringSameMessageDoesNotDuplicateNotifications() {
        var event = notification();
        var message = message(event);
        rabbit.send(RabbitQueues.EVENTS_EXCHANGE, RabbitEventType.TRIP_STARTED_NOTIFICATION.routingKey(), message);
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> assertEquals(1, count("notifications_tb")));
        rabbit.send(RabbitQueues.EVENTS_EXCHANGE, RabbitEventType.TRIP_STARTED_NOTIFICATION.routingKey(), message);
        // A subsequent marker must be consumed after the duplicate on this single-consumer queue.
        notificationSend.execute(notification());
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertEquals(2, count("consumed_messages_tb"));
            assertEquals(2, count("notifications_tb"));
        });
        verify(notificationListener, times(1)).onTripStarted(event);
    }

    @Test
    void failedAttemptRollsBackNotificationsAndReceiptBeforeRetry() {
        var attempts = new AtomicInteger();
        doAnswer(invocation -> {
            invocation.callRealMethod();
            if (attempts.incrementAndGet() == 1) throw new IllegalStateException("Simulated failure after DB write");
            return null;
        }).when(notificationListener).onTripStarted(any());
        notificationSend.execute(notification());
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertEquals(2, attempts.get());
            assertEquals(1, count("notifications_tb"));
            assertEquals(1, count("consumed_messages_tb"));
        });
    }

    @Test
    void poisonEventIsRetriedThenDeadLetteredWithoutBlockingHealthyEvents() {
        var event = new AuditEventRequestedEvent("UNKNOWN_ACTION", "USER", UUID.randomUUID(), null,
                null, null, null, null, true, "Invalid test event", Map.of(), Map.of(), List.of());
        var message = message(event);
        rabbit.send(RabbitQueues.EVENTS_EXCHANGE, RabbitEventType.AUDIT_EVENT_REQUESTED.routingKey(), message);
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                assertEquals(1, queueSize(RabbitQueues.AUDIT_EVENT_REQUESTED + ".dlq")));
        verify(auditListener, times(3)).execute(event);
        assertEquals(0, count("consumed_messages_tb"));
        assertEquals(0, count("audit_events"));
        Message failed = rabbit.receive(RabbitQueues.AUDIT_EVENT_REQUESTED + ".dlq", 5000);
        assertNotNull(failed);
        assertEquals(message.getMessageProperties().getMessageId(), failed.getMessageProperties().getMessageId());
        assertNotNull(failed.getMessageProperties().getHeader("x-death"));
        var healthy = new AuditEventRequestedEvent("CREATE", "USER", UUID.randomUUID(), null,
                null, null, null, null, true, "Healthy event", Map.of(), Map.of(), List.of());
        rabbit.send(RabbitQueues.EVENTS_EXCHANGE, RabbitEventType.AUDIT_EVENT_REQUESTED.routingKey(), message(healthy));
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertEquals(1, count("audit_events"));
            assertEquals(1, count("consumed_messages_tb"));
        });
    }

    @Test
    void jsonAdminRequestCreatesSingleAccountBeforeEmailAndRejectsDuplicateDelivery() throws Exception {
        var tenant = tenant();
        var email = UUID.randomUUID() + "@example.test";
        var event = new CreateDefaultAdminUserEvent(tenant.id(), "Prefeitura IT", "Administrador", email,
                "12345678909", "temporary-test-password");
        stopConsumers();
        adminSend.execute(event);
        Message request = rabbit.receive(RabbitQueues.SECURITY_CREATE_DEFAULT_ADMIN, 5000);
        assertNotNull(request);
        assertEquals(MessageProperties.CONTENT_TYPE_JSON, request.getMessageProperties().getContentType());
        assertEquals(event, rabbit.getMessageConverter().fromMessage(request));
        doAnswer(invocation -> {
            assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM users_tb WHERE email = ?", Integer.class, email));
            return null;
        }).when(mailSender).send(any(MimeMessage.class));
        rabbit.send(RabbitQueues.EVENTS_EXCHANGE, RabbitEventType.CREATE_DEFAULT_ADMIN_USER.routingKey(), request);
        rabbit.send(RabbitQueues.EVENTS_EXCHANGE, RabbitEventType.CREATE_DEFAULT_ADMIN_USER.routingKey(), request);
        listeners.start();
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertEquals(2, count("consumed_messages_tb"));
            verify(mailSender, times(1)).send(any(MimeMessage.class));
        });
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM users_tb WHERE email = ?", Integer.class, email));
        String hash = jdbc.queryForObject("SELECT password FROM users_tb WHERE email = ?", String.class, email);
        assertTrue(passwordEncoder.matches(event.password(), hash));
    }

    @Test
    void smtpFailureRetriesBeforeAcknowledgingEmail() {
        var attempts = new AtomicInteger();
        doAnswer(invocation -> {
            if (attempts.incrementAndGet() < 3) throw new MailSendException("Simulated SMTP failure");
            return null;
        }).when(mailSender).send(any(MimeMessage.class));
        var event = new AdminCreatedEvent(UUID.randomUUID(), "Prefeitura", "Administrador", "admin@example.test", "temporary");
        rabbit.send(RabbitQueues.EVENTS_EXCHANGE, RabbitEventType.ADMIN_CREATED.routingKey(), message(event));
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertEquals(3, attempts.get());
            assertEquals(1, count("consumed_messages_tb"));
            assertEquals(0, queueSize(RabbitQueues.NOTIFICATION_ADMIN_CREATED + ".dlq"));
        });
    }

    private TripStartedNotificationEvent notification() {
        return new TripStartedNotificationEvent(UUID.randomUUID(), UUID.randomUUID(), "Viagem IT", null, List.of());
    }

    private Message message(Object event) {
        var properties = new MessageProperties();
        properties.setMessageId(UUID.randomUUID().toString());
        properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        return rabbit.getMessageConverter().toMessage(event, properties);
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
    }

    private int queueSize(String queue) {
        var properties = rabbitAdmin.getQueueProperties(queue);
        assertNotNull(properties);
        return ((Number) properties.get("QUEUE_MESSAGE_COUNT")).intValue();
    }

    private void stopConsumers() throws InterruptedException {
        var stopped = new java.util.concurrent.CountDownLatch(1);
        listeners.stop(stopped::countDown);
        assertTrue(stopped.await(30, java.util.concurrent.TimeUnit.SECONDS));
    }
}
