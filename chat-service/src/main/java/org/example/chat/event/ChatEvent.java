package org.example.chat.event;

public record ChatEvent(String eventId, String senderId, String recipientId, String content, String routingKey) {}
