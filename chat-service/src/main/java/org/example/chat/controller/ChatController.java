package org.example.chat.controller;

import lombok.RequiredArgsConstructor;
import org.example.chat.event.MessageSentEvent;
import org.example.chat.producer.MessageEventProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class ChatController {

    private final MessageEventProducer producer;

    @PostMapping
    public ResponseEntity<String> sendMessage(@RequestBody MessageRequest request) {
        String messageId = UUID.randomUUID().toString();
        producer.publish(new MessageSentEvent(messageId, request.senderId(), request.recipientId(), request.content()), request.priority());
        return ResponseEntity.ok("Message sent: " + messageId);
    }

    record MessageRequest(String senderId, String recipientId, String content, int priority) {}
}
