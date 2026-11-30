package org.example.chat.controller;

import lombok.RequiredArgsConstructor;
import org.example.chat.event.ChatEvent;
import org.example.chat.producer.BroadcastEventProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/broadcast")
@RequiredArgsConstructor
public class BroadcastController {

    private final BroadcastEventProducer producer;

    @PostMapping
    public ResponseEntity<String> broadcast(@RequestBody BroadcastRequest request) {
        String eventId = UUID.randomUUID().toString();
        producer.broadcast(new ChatEvent(eventId, request.senderId(), request.recipientId(), request.content(), "broadcast"));
        return ResponseEntity.ok("Broadcasted: " + eventId);
    }

    record BroadcastRequest(String senderId, String recipientId, String content) {}
}
