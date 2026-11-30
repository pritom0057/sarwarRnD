package org.example.inventory.controller;

import lombok.RequiredArgsConstructor;
import org.example.inventory.consumer.ReplayEventConsumer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class ReplayController {

    private final ReplayEventConsumer replayEventConsumer;

    @PostMapping("/replay")
    public ResponseEntity<String> replay() {
        replayEventConsumer.replayAll();
        return ResponseEntity.ok("Offset reset to beginning — messages will be reprocessed");
    }
}
