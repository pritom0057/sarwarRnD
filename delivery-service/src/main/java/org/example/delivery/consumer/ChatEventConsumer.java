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
public class ChatEventConsumer {

    @RabbitListener(queues = RabbitMQConfig.MESSAGE_EVENTS_QUEUE)
    public void consumeMessageEvents(ChatEvent event, Channel channel,
                                     @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.info("[message.events.queue] key={} | {} → {}: {}",
                event.routingKey(), event.senderId(), event.recipientId(), event.content());
        channel.basicAck(deliveryTag, false);
    }

    @RabbitListener(queues = RabbitMQConfig.ALL_EVENTS_QUEUE)
    public void consumeAllEvents(ChatEvent event, Channel channel,
                                 @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.info("[all.events.queue] key={} | {} → {}: {}",
                event.routingKey(), event.senderId(), event.recipientId(), event.content());
        channel.basicAck(deliveryTag, false);
    }
}
