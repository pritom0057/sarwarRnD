package org.example.delivery.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Direct exchange
    public static final String EXCHANGE    = "chat.exchange";
    public static final String QUEUE       = "message.sent.queue";
    public static final String ROUTING_KEY = "message.sent";

    // Dead letter
    public static final String DLX         = "chat.dlx";
    public static final String DLQ         = "message.sent.dlq";
    public static final String RETRY_QUEUE = "message.sent.retry.queue";
    public static final String FINAL_DLQ   = "message.sent.final.dlq";
    public static final int    MAX_RETRIES = 3;

    // Topic exchange
    public static final String TOPIC_EXCHANGE       = "chat.topic.exchange";

    // Fanout exchange
    public static final String FANOUT_EXCHANGE       = "chat.fanout.exchange";
    public static final String FANOUT_DELIVERY_QUEUE = "fanout.delivery.queue";
    public static final String FANOUT_AUDIT_QUEUE    = "fanout.audit.queue";
    public static final String MESSAGE_EVENTS_QUEUE = "message.events.queue";
    public static final String ALL_EVENTS_QUEUE     = "all.events.queue";
    public static final String MESSAGE_PATTERN      = "message.*";
    public static final String ALL_PATTERN          = "#";

    // --- Direct ---
    @Bean
    public DirectExchange chatExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue messageSentQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange(DLX)
                .withArgument("x-max-priority", 10)
                .withArgument("x-max-length", 5)
                .withArgument("x-overflow", "drop-head")
                .build();
    }

    @Bean
    public Binding binding(Queue messageSentQueue, DirectExchange chatExchange) {
        return BindingBuilder.bind(messageSentQueue).to(chatExchange).with(ROUTING_KEY);
    }

    // --- Dead Letter ---
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX);
    }

    // Retry queue: sits under DLX, waits 10s, then dead-letters back to main exchange
    @Bean
    public Queue retryQueue() {
        return QueueBuilder.durable(RETRY_QUEUE)
                .withArgument("x-message-ttl", 10_000)
                .withArgument("x-dead-letter-exchange", EXCHANGE)
                .withArgument("x-dead-letter-routing-key", ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding retryBinding(Queue retryQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(retryQueue).to(deadLetterExchange).with(ROUTING_KEY);
    }

    // Final DLQ: receives messages after max retries exhausted (published directly by consumer)
    @Bean
    public Queue finalDeadLetterQueue() {
        return QueueBuilder.durable(FINAL_DLQ).build();
    }

    // --- Topic ---
    @Bean
    public TopicExchange chatTopicExchange() {
        return new TopicExchange(TOPIC_EXCHANGE);
    }

    @Bean
    public Queue messageEventsQueue() {
        return QueueBuilder.durable(MESSAGE_EVENTS_QUEUE).build();
    }

    @Bean
    public Queue allEventsQueue() {
        return QueueBuilder.durable(ALL_EVENTS_QUEUE).build();
    }

    @Bean
    public Binding messageEventsBinding(Queue messageEventsQueue, TopicExchange chatTopicExchange) {
        return BindingBuilder.bind(messageEventsQueue).to(chatTopicExchange).with(MESSAGE_PATTERN);
    }

    @Bean
    public Binding allEventsBinding(Queue allEventsQueue, TopicExchange chatTopicExchange) {
        return BindingBuilder.bind(allEventsQueue).to(chatTopicExchange).with(ALL_PATTERN);
    }

    // --- Fanout ---
    @Bean
    public FanoutExchange chatFanoutExchange() {
        return new FanoutExchange(FANOUT_EXCHANGE);
    }

    @Bean
    public Queue fanoutDeliveryQueue() {
        return QueueBuilder.durable(FANOUT_DELIVERY_QUEUE).build();
    }

    @Bean
    public Queue fanoutAuditQueue() {
        return QueueBuilder.durable(FANOUT_AUDIT_QUEUE).build();
    }

    @Bean
    public Binding fanoutDeliveryBinding(Queue fanoutDeliveryQueue, FanoutExchange chatFanoutExchange) {
        return BindingBuilder.bind(fanoutDeliveryQueue).to(chatFanoutExchange);
    }

    @Bean
    public Binding fanoutAuditBinding(Queue fanoutAuditQueue, FanoutExchange chatFanoutExchange) {
        return BindingBuilder.bind(fanoutAuditQueue).to(chatFanoutExchange);
    }

    // --- Shared ---
    @Bean
    public MessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
