package org.example.payment.consumer;

import lombok.extern.slf4j.Slf4j;
import org.example.payment.event.OrderPlacedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderEventConsumer {

    @KafkaListener(topics = "orders", groupId = "payment-service")
    public void consume(OrderPlacedEvent event) {
        log.info("[Payment][Broadcast] Processing payment for orderId={}, product='{}', qty={}", event.orderId(), event.product(), event.quantity());
    }

    @KafkaListener(topics = "orders.dispatch", groupId = "order-processors")
    public void consumeDispatch(OrderPlacedEvent event) {
        log.info("[Payment][LoadBalancer] Processing payment for orderId={}, product='{}', qty={}", event.orderId(), event.product(), event.quantity());
    }

    @KafkaListener(topics = "orders.manual", groupId = "payment-manual")
    public void consumeManual(OrderPlacedEvent event, Acknowledgment acknowledgment) {
        log.info("[Payment][ManualAck] Processing payment for orderId={}, product='{}', qty={}", event.orderId(), event.product(), event.quantity());
        acknowledgment.acknowledge();
        log.info("[Payment][ManualAck] Acknowledged orderId={}", event.orderId());
    }

    @KafkaListener(topics = "orders.partitioned", groupId = "payment-partitioned")
    public void consumePartitioned(OrderPlacedEvent event, @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {
        log.info("[Payment][Partitioned] partition={} | customerId={} | orderId={} | product='{}'",
                partition, event.customerId(), event.orderId(), event.product());
    }
}
