package org.example.payment.event;

public record OrderPlacedEvent(String orderId, String customerId, String product, int quantity) {}
