package com.rota.facil.messaging.consumer;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.aop.ProxyMethodInvocation;
import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;

import java.time.Duration;

/** Re-enters the entire downstream advice chain, including the transaction, on every attempt. */
public class RabbitConsumerRetryInterceptor implements MethodInterceptor {
    private final RetryTemplate retry;

    public RabbitConsumerRetryInterceptor(int maxRetries, long initialInterval) {
        retry = new RetryTemplate(RetryPolicy.builder().maxRetries(maxRetries)
                .delay(Duration.ofMillis(initialInterval)).multiplier(2)
                .maxDelay(Duration.ofMillis(Math.max(initialInterval, 5000))).build());
    }

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        if (!(invocation instanceof ProxyMethodInvocation proxy)) {
            throw new IllegalStateException("RabbitMQ retry requires a clonable Spring method invocation");
        }
        try {
            // Reusing invocation.proceed() would skip already traversed interceptors after the first attempt.
            return retry.execute(() -> proxy.invocableClone().proceed());
        } catch (RetryException failure) {
            throw new AmqpRejectAndDontRequeueException("Event processing exhausted retries", true, failure.getCause());
        }
    }
}
