package org.example.delivery.controller;

import lombok.RequiredArgsConstructor;
import org.example.delivery.event.MessageSentEvent;
import org.example.delivery.service.DeliveryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @GetMapping("/messages/{recipientId}")
    public List<MessageSentEvent> getMessages(@PathVariable String recipientId) {
        return deliveryService.getMessages(recipientId);
    }
}
