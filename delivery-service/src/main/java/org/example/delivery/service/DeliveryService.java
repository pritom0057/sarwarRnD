package org.example.delivery.service;

import lombok.extern.slf4j.Slf4j;
import org.example.delivery.event.MessageSentEvent;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class DeliveryService {

    private final Map<String, List<MessageSentEvent>> inbox = new ConcurrentHashMap<>();

    public void deliver(MessageSentEvent event) {
        inbox.computeIfAbsent(event.recipientId(), k -> new ArrayList<>()).add(event);
        log.info("Delivered message [{}] from {} to {}", event.messageId(), event.senderId(), event.recipientId());
    }

    public List<MessageSentEvent> getMessages(String recipientId) {
        return inbox.getOrDefault(recipientId, List.of());
    }
}
