package com.bank.controller;

import com.bank.dto.AccountDto;
import com.bank.entity.Account;
import com.bank.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * AccountController - REST API for bank account operations.
 * Base URL: /api/accounts
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // ============================================================
    // POST /api/accounts
    // Open a new account for an existing customer
    // ============================================================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TELLER')")
    public ResponseEntity<AccountDto.AccountResponse> createAccount(
            @Valid @RequestBody AccountDto.CreateAccountRequest request) {

        AccountDto.AccountResponse response = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================================================
    // GET /api/accounts/{accountNumber}
    // Get account details by account number
    // ============================================================

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountDto.AccountResponse> getAccount(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(accountService.getAccountByNumber(accountNumber));
    }

    // ============================================================
    // GET /api/accounts/customer/{customerId}?page=0&size=5
    // List all accounts belonging to a customer
    // ============================================================

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<AccountDto.AccountResponse>> getAccountsByCustomer(
            @PathVariable Long customerId,
            @PageableDefault(size = 5) Pageable pageable) {

        return ResponseEntity.ok(accountService.getAccountsByCustomer(customerId, pageable));
    }

    // ============================================================
    // PUT /api/accounts/{accountNumber}/status?newStatus=FROZEN
    // Update account status (ACTIVE, FROZEN, CLOSED, INACTIVE)
    // ADMIN only - sensitive operation
    // ============================================================

    @PutMapping("/{accountNumber}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AccountDto.AccountResponse> updateStatus(
            @PathVariable String accountNumber,
            @RequestParam Account.AccountStatus newStatus) {

        return ResponseEntity.ok(accountService.updateAccountStatus(accountNumber, newStatus));
    }
}
