package org.example.chat.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.chat.config.RabbitMQConfig;
import org.example.chat.event.MessageSentEvent;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publish(MessageSentEvent event, int priority) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, event, message -> {
            message.getMessageProperties().setPriority(priority);
            return message;
        });
        log.info("Published with priority={}: {}", priority, event);
    }
}
