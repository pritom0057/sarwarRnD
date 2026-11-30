package org.example.chat.event;

public record MessageSentEvent(String messageId, String senderId, String recipientId, String content) {}
