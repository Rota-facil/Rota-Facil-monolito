package com.rota.facil.notification.config;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import static org.junit.jupiter.api.Assertions.*;
class AsyncNotificationConfigTest {
    @Test void shouldConfigureEmailExecutor() {
        var executor = (ThreadPoolTaskExecutor) new AsyncNotificationConfig().emailTaskExecutor();
        try {
            assertEquals(2, executor.getCorePoolSize());
            assertEquals(8, executor.getMaxPoolSize());
            assertEquals(100, executor.getThreadPoolExecutor().getQueue().remainingCapacity());
            assertEquals("rota-facil-email-", executor.getThreadNamePrefix());
        } finally { executor.shutdown(); }
    }
}
