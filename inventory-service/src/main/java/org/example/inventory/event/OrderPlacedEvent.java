package org.example.inventory.event;

public record OrderPlacedEvent(String orderId, String customerId, String product, int quantity) {}
