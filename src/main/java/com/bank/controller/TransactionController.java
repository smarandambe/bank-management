package com.bank.controller;

import com.bank.dto.AccountDto;
import com.bank.dto.TransactionDto;
import com.bank.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * TransactionController - REST API for financial operations.
 * Base URL: /api/transactions
 *
 * All endpoints require at minimum TELLER or ADMIN role.
 * (Enforced both in SecurityConfig and @PreAuthorize per method)
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // ============================================================
    // POST /api/transactions/deposit
    // Deposit money into an account
    // ============================================================

    @PostMapping("/deposit")
    @PreAuthorize("hasAnyRole('ADMIN', 'TELLER')")
    public ResponseEntity<TransactionDto> deposit(
            @Valid @RequestBody AccountDto.TransactionRequest request) {

        return ResponseEntity.ok(transactionService.deposit(request));
    }

    // ============================================================
    // POST /api/transactions/withdraw
    // Withdraw money from an account
    // ============================================================

    @PostMapping("/withdraw")
    @PreAuthorize("hasAnyRole('ADMIN', 'TELLER')")
    public ResponseEntity<TransactionDto> withdraw(
            @Valid @RequestBody AccountDto.TransactionRequest request) {

        return ResponseEntity.ok(transactionService.withdraw(request));
    }

    // ============================================================
    // POST /api/transactions/transfer
    // Transfer money between two accounts
    // ============================================================

    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('ADMIN', 'TELLER')")
    public ResponseEntity<TransactionDto> transfer(
            @Valid @RequestBody AccountDto.TransferRequest request) {

        return ResponseEntity.ok(transactionService.transfer(request));
    }

    // ============================================================
    // GET /api/transactions/account/{accountNumber}?page=0&size=10
    // Get transaction history for an account (paginated, newest first)
    // ============================================================

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<Page<TransactionDto>> getAccountTransactions(
            @PathVariable String accountNumber,
            @PageableDefault(size = 10) Pageable pageable) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByAccount(accountNumber, pageable));
    }

    // ============================================================
    // GET /api/transactions/reference/{referenceNumber}
    // Look up a specific transaction by its reference number
    // ============================================================

    @GetMapping("/reference/{referenceNumber}")
    public ResponseEntity<TransactionDto> getTransactionByReference(
            @PathVariable String referenceNumber) {

        return ResponseEntity.ok(
                transactionService.getTransactionByReference(referenceNumber));
    }
}
