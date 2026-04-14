package com.bank.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Account entity mapped to the 'accounts' table.
 * Each account belongs to exactly one Customer (Many-to-One).
 * Using BigDecimal for monetary values to avoid floating-point precision issues.
 */
@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique account number (e.g., "ACC-1000000001") */
    @Column(name = "account_number", nullable = false, unique = true, length = 20)
    private String accountNumber;

    /**
     * Enum mapped to a STRING column.
     * EnumType.STRING stores "SAVINGS" or "CURRENT" instead of 0 or 1,
     * which makes the database readable and avoids ordering issues.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    /** BigDecimal ensures exact decimal arithmetic for money */
    @DecimalMin(value = "0.00", message = "Balance cannot be negative")
    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    /**
     * Many accounts belong to one customer.
     * FetchType.LAZY: customer data is loaded on demand (not eagerly joined)
     * which is the recommended default to avoid N+1 query problems.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /** Enum for account types */
    public enum AccountType {
        SAVINGS, CURRENT
    }

    /** Enum for account status */
    public enum AccountStatus {
        ACTIVE, INACTIVE, FROZEN, CLOSED
    }
}
