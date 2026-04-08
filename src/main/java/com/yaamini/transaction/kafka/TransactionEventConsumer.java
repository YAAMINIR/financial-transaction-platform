package com.yaamini.transaction.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yaamini.transaction.model.Transaction;
import com.yaamini.transaction.model.TransactionStatus;
import com.yaamini.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventConsumer {

    private final TransactionRepository transactionRepository;
    private final ObjectMapper objectMapper;

    @RetryableTopic(attempts = "3", backoff = @Backoff(delay = 1000, multiplier = 2), dltTopicSuffix = ".DLT")
    @KafkaListener(topics = "transactions.submitted", groupId = "transaction-processor")
    public void processTransaction(String payload) {
        try {
            Transaction tx = objectMapper.readValue(payload, Transaction.class);
            log.info("Processing transaction: {}", tx.getId());
            // Core payment validation and processing
            if (tx.getAmount() <= 0) throw new IllegalArgumentException("Invalid amount");
            transactionRepository.updateStatus(tx.getId(), TransactionStatus.COMPLETED);
            log.info("Transaction {} completed", tx.getId());
        } catch (Exception e) {
            log.error("Error processing transaction: {}", e.getMessage());
            throw new RuntimeException("Transaction processing failed", e);
        }
    }

    @KafkaListener(topics = "transactions.submitted.DLT", groupId = "transaction-dlq")
    public void handleDLQ(String payload) {
        log.error("Transaction in DLQ — manual review: {}", payload);
    }
}
