package com.rota.facil.messaging.consumer;

import org.aopalliance.intercept.MethodInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.aop.framework.ProxyFactory;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class RabbitConsumerRetryInterceptorTest {
    interface Handler {
        void execute();
    }

    @Test
    void reentersTransactionAdviceOnEveryAttempt() {
        var adviceCalls = new AtomicInteger();
        var handlerCalls = new AtomicInteger();
        var handler = proxy(adviceCalls, () -> {
            if (handlerCalls.incrementAndGet() < 3) throw new IllegalStateException("Transient failure");
        });
        handler.execute();
        assertEquals(3, handlerCalls.get());
        assertEquals(3, adviceCalls.get());
    }

    @Test
    void rejectsWithoutRequeueAfterThreeFailedAttempts() {
        var adviceCalls = new AtomicInteger();
        var handler = proxy(adviceCalls, () -> { throw new IllegalStateException("Permanent failure"); });
        assertThrows(AmqpRejectAndDontRequeueException.class, handler::execute);
        assertEquals(3, adviceCalls.get());
    }

    private Handler proxy(AtomicInteger adviceCalls, Handler target) {
        var factory = new ProxyFactory(target);
        factory.addAdvice(new RabbitConsumerRetryInterceptor(2, 1));
        factory.addAdvice((MethodInterceptor) invocation -> {
            adviceCalls.incrementAndGet();
            return invocation.proceed();
        });
        return (Handler) factory.getProxy();
    }
}
