package com.yaamini.transaction.controller;

import com.yaamini.transaction.model.Transaction;
import com.yaamini.transaction.model.TransactionRequest;
import com.yaamini.transaction.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Transaction> submitTransaction(@Valid @RequestBody TransactionRequest request) {
        log.info("Transaction request: amount={}, from={}", request.getAmount(), request.getFromAccountId());
        return ResponseEntity.accepted().body(transactionService.submitTransaction(request));
    }

    @GetMapping("/{transactionId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Transaction> getTransaction(@PathVariable UUID transactionId) {
        return transactionService.findById(transactionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/account/{accountId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getAccountTransactions(@PathVariable String accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(transactionService.getTransactionsByAccount(accountId, page, size));
    }
}
