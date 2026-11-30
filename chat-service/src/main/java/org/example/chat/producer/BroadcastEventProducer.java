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
public class BroadcastEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public void broadcast(ChatEvent event) {
        // fanout ignores routing key — empty string is convention
        rabbitTemplate.convertAndSend(RabbitMQConfig.FANOUT_EXCHANGE, "", event);
        log.info("Broadcasted to fanout exchange [{}]", RabbitMQConfig.FANOUT_EXCHANGE);
    }
}
