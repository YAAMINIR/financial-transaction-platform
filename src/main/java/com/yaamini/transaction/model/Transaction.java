package com.yaamini.transaction.model;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Transaction implements Serializable {
    @Id
    private UUID id;
    private String fromAccountId;
    private String toAccountId;
    private double amount;
    private String currency;
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
    private Instant createdAt;
    private Instant processedAt;
}
