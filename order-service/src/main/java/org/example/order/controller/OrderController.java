package org.example.order.controller;

import lombok.RequiredArgsConstructor;
import org.example.order.event.OrderPlacedEvent;
import org.example.order.producer.OrderEventProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderEventProducer producer;

    @PostMapping
    public ResponseEntity<String> placeOrder(@RequestBody OrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        producer.publish(new OrderPlacedEvent(orderId, request.customerId(), request.product(), request.quantity()));
        return ResponseEntity.accepted().body("[Broadcast] Order placed: " + orderId);
    }

    @PostMapping("/dispatch")
    public ResponseEntity<String> dispatchOrder(@RequestBody OrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        producer.publishDispatch(new OrderPlacedEvent(orderId, request.customerId(), request.product(), request.quantity()));
        return ResponseEntity.accepted().body("[LoadBalancer] Order placed: " + orderId);
    }

    @PostMapping("/manual")
    public ResponseEntity<String> manualOrder(@RequestBody OrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        producer.publishManual(new OrderPlacedEvent(orderId, request.customerId(), request.product(), request.quantity()));
        return ResponseEntity.accepted().body("[ManualAck] Order placed: " + orderId);
    }

    @PostMapping("/replay")
    public ResponseEntity<String> replayOrder(@RequestBody OrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        producer.publishReplay(new OrderPlacedEvent(orderId, request.customerId(), request.product(), request.quantity()));
        return ResponseEntity.accepted().body("[Replay] Order placed: " + orderId);
    }

    @PostMapping("/partitioned")
    public ResponseEntity<String> partitionedOrder(@RequestBody OrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        producer.publishPartitioned(new OrderPlacedEvent(orderId, request.customerId(), request.product(), request.quantity()));
        return ResponseEntity.accepted().body("[Partitioned] Order placed: " + orderId + " | customerKey=" + request.customerId());
    }

    @PostMapping("/scaling")
    public ResponseEntity<String> scalingOrder(@RequestBody OrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        producer.publishScaling(new OrderPlacedEvent(orderId, request.customerId(), request.product(), request.quantity()));
        return ResponseEntity.accepted().body("[Scaling] Order placed: " + orderId);
    }

    public record OrderRequest(String customerId, String product, int quantity) {}
}
