package com.Inventory.Inventory.controller;

import com.Inventory.Inventory.model.TransactionLog;
import com.Inventory.Inventory.repository.TransactionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class TransactionLogController {

    private final TransactionLogRepository transactionLogRepository;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TransactionLog>> getAllLogs() {
        return ResponseEntity.ok(transactionLogRepository.findAll());
    }

    @GetMapping("/product/{productId}")
    @PreAuthorize("hasAnyRole('ADMIN','DEALER')")
    public ResponseEntity<List<TransactionLog>> getLogsByProduct(@PathVariable Long productId) {
        List<TransactionLog> logs = transactionLogRepository.findAll()
                .stream()
                .filter(log -> log.getProductId().equals(productId))
                .toList();
        return ResponseEntity.ok(logs);
    }
}