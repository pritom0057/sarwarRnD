package org.example.order.event;

public record OrderPlacedEvent(String orderId, String customerId, String product, int quantity) {}
