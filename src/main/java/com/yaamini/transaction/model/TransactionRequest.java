package com.yaamini.transaction.model;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class TransactionRequest {
    @NotBlank private String fromAccountId;
    @NotBlank private String toAccountId;
    @Positive private double amount;
    @NotBlank private String currency;
}
