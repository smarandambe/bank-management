package com.bank.dto;

import com.bank.entity.Account;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Objects (DTOs) separate the API contract from the internal entity model.
 * Benefits:
 *  - Hides sensitive fields (e.g., internal IDs, audit timestamps)
 *  - Allows different request/response shapes
 *  - Prevents accidental data exposure
 */
public class AccountDto {

    // ============================================================
    // REQUEST DTO: Used when creating a new account
    // ============================================================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateAccountRequest {

        @NotNull(message = "Customer ID is required")
        private Long customerId;

        @NotNull(message = "Account type is required")
        private Account.AccountType accountType;

        @DecimalMin(value = "500.00", message = "Minimum opening deposit is 500.00")
        @NotNull(message = "Initial deposit is required")
        private BigDecimal initialDeposit;
    }

    // ============================================================
    // REQUEST DTO: Used for deposit/withdrawal operations
    // ============================================================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionRequest {

        @NotBlank(message = "Account number is required")
        private String accountNumber;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1.00", message = "Minimum transaction amount is 1.00")
        private BigDecimal amount;

        @Size(max = 255, message = "Description must not exceed 255 characters")
        private String description;
    }

    // ============================================================
    // REQUEST DTO: Used for transfer between two accounts
    // ============================================================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransferRequest {

        @NotBlank(message = "Source account number is required")
        private String fromAccountNumber;

        @NotBlank(message = "Destination account number is required")
        private String toAccountNumber;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1.00", message = "Minimum transfer amount is 1.00")
        private BigDecimal amount;

        @Size(max = 255)
        private String description;
    }

    // ============================================================
    // RESPONSE DTO: Returned to client when reading an account
    // ============================================================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountResponse {
        private Long id;
        private String accountNumber;
        private Account.AccountType accountType;
        private BigDecimal balance;
        private Account.AccountStatus status;
        private Long customerId;
        private String customerName;
        private LocalDateTime createdAt;
    }
}
