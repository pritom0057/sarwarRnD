package org.example.delivery.event;

public record ChatEvent(String eventId, String senderId, String recipientId, String content, String routingKey) {}
