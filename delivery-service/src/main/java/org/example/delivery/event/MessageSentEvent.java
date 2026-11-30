package org.example.delivery.event;

public record MessageSentEvent(String messageId, String senderId, String recipientId, String content) {}
