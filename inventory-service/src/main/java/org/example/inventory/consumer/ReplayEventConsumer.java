package org.example.inventory.consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.TopicPartition;
import org.example.inventory.event.OrderPlacedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.ConsumerSeekAware;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class ReplayEventConsumer implements ConsumerSeekAware {

    private ConsumerSeekCallback seekCallback;
    private final Set<TopicPartition> assignedPartitions = ConcurrentHashMap.newKeySet();

    @Override
    public void registerSeekCallback(ConsumerSeekCallback callback) {
        this.seekCallback = callback;
    }

    @Override
    public void onPartitionsAssigned(Map<TopicPartition, Long> assignments, ConsumerSeekCallback callback) {
        assignedPartitions.addAll(assignments.keySet());
    }

    @Override
    public void onIdleContainer(Map<TopicPartition, Long> assignments, ConsumerSeekCallback callback) {
    }

    @KafkaListener(topics = "orders.replay", groupId = "inventory-replay")
    public void consume(OrderPlacedEvent event) {
        log.info("[Inventory][Replay] Reserving {} unit(s) of '{}' for orderId={}", event.quantity(), event.product(), event.orderId());
    }

    public void replayAll() {
        assignedPartitions.forEach(partition -> {
            seekCallback.seekToBeginning(partition.topic(), partition.partition());
            log.info("[Inventory][Replay] Seeking to beginning — topic={}, partition={}", partition.topic(), partition.partition());
        });
    }
}
