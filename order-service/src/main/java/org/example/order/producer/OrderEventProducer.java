package org.example.order.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.order.config.KafkaTopicConfig;
import org.example.order.event.OrderPlacedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventProducer {

    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    public void publish(OrderPlacedEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.ORDERS_TOPIC, event.orderId(), event);
        log.info("[Broadcast] Published order: orderId={}, product={}, quantity={}", event.orderId(), event.product(), event.quantity());
    }

    public void publishDispatch(OrderPlacedEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.ORDERS_DISPATCH_TOPIC, event.orderId(), event);
        log.info("[LoadBalancer] Published order: orderId={}, product={}, quantity={}", event.orderId(), event.product(), event.quantity());
    }

    public void publishManual(OrderPlacedEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.ORDERS_MANUAL_TOPIC, event.orderId(), event);
        log.info("[ManualAck] Published order: orderId={}, product={}, quantity={}", event.orderId(), event.product(), event.quantity());
    }

    public void publishReplay(OrderPlacedEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.ORDERS_REPLAY_TOPIC, event.orderId(), event);
        log.info("[Replay] Published order: orderId={}, product={}, quantity={}", event.orderId(), event.product(), event.quantity());
    }

    public void publishPartitioned(OrderPlacedEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.ORDERS_PARTITIONED_TOPIC, event.customerId(), event);
        log.info("[Partitioned] Published order: customerId={}, orderId={}, product={}", event.customerId(), event.orderId(), event.product());
    }

    public void publishScaling(OrderPlacedEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.ORDERS_SCALING_TOPIC, event);
        log.info("[Scaling] Published order: orderId={}, product={}", event.orderId(), event.product());
    }
}
