package org.example.inventory.consumer;

import lombok.extern.slf4j.Slf4j;
import org.example.inventory.event.OrderPlacedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderEventConsumer {

    @KafkaListener(topics = "orders", groupId = "inventory-service")
    public void consume(OrderPlacedEvent event) {
        log.info("[Inventory][Broadcast] Reserving {} unit(s) of '{}' for orderId={}", event.quantity(), event.product(), event.orderId());
    }

    @KafkaListener(topics = "orders.dispatch", groupId = "order-processors")
    public void consumeDispatch(OrderPlacedEvent event) {
        log.info("[Inventory][LoadBalancer] Reserving {} unit(s) of '{}' for orderId={}", event.quantity(), event.product(), event.orderId());
    }

    @KafkaListener(topics = "orders.manual", groupId = "inventory-manual")
    public void consumeManual(OrderPlacedEvent event, Acknowledgment acknowledgment) {
        log.info("[Inventory][ManualAck] Reserving {} unit(s) of '{}' for orderId={}", event.quantity(), event.product(), event.orderId());
        acknowledgment.acknowledge();
        log.info("[Inventory][ManualAck] Acknowledged orderId={}", event.orderId());
    }

    @KafkaListener(topics = "orders.partitioned", groupId = "inventory-partitioned")
    public void consumePartitioned(OrderPlacedEvent event, @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {
        log.info("[Inventory][Partitioned] partition={} | customerId={} | orderId={} | product='{}'",
                partition, event.customerId(), event.orderId(), event.product());
    }

    @KafkaListener(topics = "orders.scaling", groupId = "scaling-group", concurrency = "1")
    public void consumeScaling(OrderPlacedEvent event, @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {
        log.info("[Inventory][Scaling] thread={} | partition={} | orderId={}",
                Thread.currentThread().getName(), partition, event.orderId());
    }
}
