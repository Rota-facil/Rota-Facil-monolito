package com.rota.facil.messaging.config;

import com.rota.facil.messaging.consumer.RabbitConsumerTransactionInterceptor;
import com.rota.facil.messaging.consumer.RabbitConsumerRetryInterceptor;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.amqp.autoconfigure.RabbitTemplateConfigurer;
import org.springframework.boot.amqp.autoconfigure.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.ArrayList;

@Configuration
@EnableRabbit
public class RabbitConfig {
    @Bean
    public MessageConverter rabbitMessageConverter() {
        return new JacksonJsonMessageConverter("com.rota.facil.messaging.events.internal");
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, RabbitTemplateConfigurer configurer,
                                         MessageConverter rabbitMessageConverter) {
        var template = new RabbitTemplate();
        configurer.configure(template, connectionFactory);
        template.setMessageConverter(rabbitMessageConverter);
        template.setMandatory(true);
        return template;
    }

    @Bean
    public Declarables rabbitTopology() {
        var events = new TopicExchange(RabbitQueues.EVENTS_EXCHANGE, true, false);
        var failures = new DirectExchange(RabbitQueues.DEAD_LETTER_EXCHANGE, true, false);
        var declarations = new ArrayList<Declarable>();
        declarations.add(events);
        declarations.add(failures);
        for (var subscription : RabbitQueues.subscriptions()) {
            Queue queue = QueueBuilder.durable(subscription.queue()).quorum()
                    .deadLetterExchange(failures.getName()).deadLetterRoutingKey(subscription.queue())
                    .withArgument("x-dead-letter-strategy", "at-least-once")
                    .overflow(QueueBuilder.Overflow.rejectPublish).build();
            Queue dead = QueueBuilder.durable(subscription.deadLetterQueue()).quorum().build();
            declarations.add(queue);
            declarations.add(dead);
            declarations.add(BindingBuilder.bind(queue).to(events).with(subscription.eventType().routingKey()));
            declarations.add(BindingBuilder.bind(dead).to(failures).with(subscription.queue()));
        }
        return new Declarables(declarations);
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory, SimpleRabbitListenerContainerFactoryConfigurer configurer,
            MessageConverter rabbitMessageConverter, JdbcTemplate jdbc, PlatformTransactionManager manager,
            @Value("${app.messaging.consumer.max-retries:2}") int maxRetries,
            @Value("${app.messaging.consumer.initial-interval-ms:1000}") long initialInterval) {
        var factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(rabbitMessageConverter);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        factory.setDefaultRequeueRejected(false);
        factory.setAdviceChain(new RabbitConsumerRetryInterceptor(maxRetries, initialInterval),
                new RabbitConsumerTransactionInterceptor(jdbc, manager));
        return factory;
    }
}
