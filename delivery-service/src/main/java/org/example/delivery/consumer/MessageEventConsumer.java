package org.example.delivery.consumer;

import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.delivery.config.RabbitMQConfig;
import org.example.delivery.event.MessageSentEvent;
import org.example.delivery.service.DeliveryService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageEventConsumer {

    private final DeliveryService deliveryService;
    private final RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consume(MessageSentEvent event,
                        Channel channel,
                        @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag,
                        @Header(value = "x-death", required = false) List<Map<String, Object>> xDeath)
            throws IOException {

        log.info("Received: {}", event);

        if ("fail".equalsIgnoreCase(event.content())) {
            int retryCount = getRetryCount(xDeath);

            if (retryCount >= RabbitMQConfig.MAX_RETRIES) {
                log.warn("Max retries exhausted (attempt {}) for messageId={} — giving up", retryCount + 1, event.messageId());
                rabbitTemplate.convertAndSend("", RabbitMQConfig.FINAL_DLQ, event);
                channel.basicAck(deliveryTag, false);
            } else {
                log.warn("Attempt {} failed for messageId={} — retrying in 10s", retryCount + 1, event.messageId());
                channel.basicNack(deliveryTag, false, false);
            }
            return;
        }

        deliveryService.deliver(event);
        channel.basicAck(deliveryTag, false);
    }

    private int getRetryCount(List<Map<String, Object>> xDeath) {
        if (xDeath == null || xDeath.isEmpty()) return 0;
        return xDeath.stream()
                .mapToInt(d -> ((Long) d.get("count")).intValue())
                .sum();
    }
}
