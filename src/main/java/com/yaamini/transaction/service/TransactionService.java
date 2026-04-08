package com.yaamini.transaction.service;

import com.yaamini.transaction.kafka.TransactionEventProducer;
import com.yaamini.transaction.model.Transaction;
import com.yaamini.transaction.model.TransactionRequest;
import com.yaamini.transaction.model.TransactionStatus;
import com.yaamini.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionEventProducer eventProducer;
    private final AccountCacheService accountCacheService;

    @Transactional
    public Transaction submitTransaction(TransactionRequest request) {
        double balance = accountCacheService.getCachedBalance(request.getFromAccountId());
        if (balance < request.getAmount()) {
            throw new IllegalStateException("Insufficient funds for account: " + request.getFromAccountId());
        }
        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID())
                .fromAccountId(request.getFromAccountId())
                .toAccountId(request.getToAccountId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(TransactionStatus.PENDING)
                .createdAt(Instant.now())
                .build();
        Transaction saved = transactionRepository.save(transaction);
        eventProducer.publishTransactionEvent(saved);
        log.info("Transaction {} submitted to Kafka", saved.getId());
        return saved;
    }

    @Cacheable(value = "transactions", key = "#transactionId")
    public Optional<Transaction> findById(UUID transactionId) {
        return transactionRepository.findById(transactionId);
    }

    public Page<Transaction> getTransactionsByAccount(String accountId, int page, int size) {
        return transactionRepository.findByFromAccountIdOrToAccountId(
                accountId, accountId, PageRequest.of(page, size));
    }
}
