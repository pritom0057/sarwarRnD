package org.example.delivery.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.example.delivery.config.RabbitMQConfig;
import org.example.delivery.event.MessageSentEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class DeadLetterConsumer {

    @RabbitListener(queues = RabbitMQConfig.FINAL_DLQ)
    public void consume(MessageSentEvent event, Channel channel,
                        @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.warn("[DLQ] Dead letter received — messageId={} from={} to={}",
                event.messageId(), event.senderId(), event.recipientId());
        channel.basicAck(deliveryTag, false);
    }
}
