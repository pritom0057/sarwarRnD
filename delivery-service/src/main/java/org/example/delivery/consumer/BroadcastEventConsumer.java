package org.example.delivery.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.example.delivery.config.RabbitMQConfig;
import org.example.delivery.event.ChatEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class BroadcastEventConsumer {

    @RabbitListener(queues = RabbitMQConfig.FANOUT_DELIVERY_QUEUE)
    public void consumeDelivery(ChatEvent event, Channel channel,
                                @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.info("[fanout.delivery.queue] {} → {}: {}", event.senderId(), event.recipientId(), event.content());
        channel.basicAck(deliveryTag, false);
    }

    @RabbitListener(queues = RabbitMQConfig.FANOUT_AUDIT_QUEUE)
    public void consumeAudit(ChatEvent event, Channel channel,
                             @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.info("[fanout.audit.queue] AUDIT — eventId={} from={}", event.eventId(), event.senderId());
        channel.basicAck(deliveryTag, false);
    }
}
