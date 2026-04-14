package com.bank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction entity tracks every deposit, withdrawal, and transfer.
 * Each transaction is linked to one account (the primary account involved).
 * For transfers, both source and destination account IDs are stored as plain longs
 * to keep the relationship simple and avoid complex bidirectional mappings.
 */
@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique reference number for each transaction (for audit trail) */
    @Column(name = "reference_number", nullable = false, unique = true, length = 30)
    private String referenceNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType transactionType;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    /** Balance of the account AFTER this transaction (for statement generation) */
    @Column(name = "balance_after", nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "description", length = 255)
    private String description;

    /**
     * The account this transaction belongs to.
     * Lazy fetch - we often only need the account ID, not the full entity.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    /**
     * For TRANSFER transactions: stores the ID of the other account involved.
     * null for DEPOSIT and WITHDRAWAL types.
     */
    @Column(name = "related_account_id")
    private Long relatedAccountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TransactionStatus status = TransactionStatus.SUCCESS;

    /** Timestamp when the transaction occurred */
    @Column(name = "transaction_date", updatable = false)
    private LocalDateTime transactionDate;

    @PrePersist
    protected void onCreate() {
        this.transactionDate = LocalDateTime.now();
    }

    /** Enum for the type of transaction */
    public enum TransactionType {
        DEPOSIT, WITHDRAWAL, TRANSFER
    }

    /** Enum for transaction result status */
    public enum TransactionStatus {
        SUCCESS, FAILED, PENDING
    }
}
