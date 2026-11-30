package org.example.chat.controller;

import lombok.RequiredArgsConstructor;
import org.example.chat.event.ChatEvent;
import org.example.chat.producer.ChatEventProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final ChatEventProducer producer;

    @PostMapping
    public ResponseEntity<String> publishEvent(@RequestBody EventRequest request) {
        String eventId = UUID.randomUUID().toString();
        producer.publish(new ChatEvent(eventId, request.senderId(), request.recipientId(), request.content(), request.routingKey()));
        return ResponseEntity.ok("Event published: " + eventId + " with key: " + request.routingKey());
    }

    record EventRequest(String senderId, String recipientId, String content, String routingKey) {}
}
