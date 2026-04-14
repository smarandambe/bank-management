package com.bank.dto;

import com.bank.entity.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO for Transaction responses */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDto {
    private Long id;
    private String referenceNumber;
    private Transaction.TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String description;
    private String accountNumber;
    private Long relatedAccountId;
    private Transaction.TransactionStatus status;
    private LocalDateTime transactionDate;
}
