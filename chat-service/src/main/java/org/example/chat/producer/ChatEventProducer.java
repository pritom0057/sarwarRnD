package org.example.chat.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.chat.config.RabbitMQConfig;
import org.example.chat.event.ChatEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publish(ChatEvent event) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.TOPIC_EXCHANGE, event.routingKey(), event);
        log.info("Published to topic exchange [{}] with key [{}]", RabbitMQConfig.TOPIC_EXCHANGE, event.routingKey());
    }
}
