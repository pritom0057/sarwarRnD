package org.example.chat.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
    public static final String DLX   = "chat.dlx";
    public static final String DLQ   = "message.sent.dlq";

    // Topic exchange
    public static final String TOPIC_EXCHANGE         = "chat.topic.exchange";

    // Fanout exchange
    public static final String FANOUT_EXCHANGE        = "chat.fanout.exchange";
    public static final String FANOUT_DELIVERY_QUEUE  = "fanout.delivery.queue";
    public static final String FANOUT_AUDIT_QUEUE     = "fanout.audit.queue";
    public static final String MESSAGE_EVENTS_QUEUE   = "message.events.queue";
    public static final String ALL_EVENTS_QUEUE       = "all.events.queue";
    public static final String MESSAGE_PATTERN        = "message.*";
    public static final String ALL_PATTERN            = "#";

    // --- Direct ---
    @Bean
    public DirectExchange chatExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue messageSentQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange(DLX)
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

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    public Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(ROUTING_KEY);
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
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
