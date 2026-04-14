package com.bank.service;

import com.bank.dto.AccountDto;
import com.bank.entity.Account;
import com.bank.entity.Customer;
import com.bank.exception.AccountNotActiveException;
import com.bank.exception.InvalidRequestException;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.AccountRepository;
import com.bank.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * AccountService manages account creation, status changes, and balance queries.
 * Transaction operations (deposit/withdraw/transfer) are handled by TransactionService
 * to maintain Single Responsibility Principle.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    // ============================================================
    // CREATE ACCOUNT
    // ============================================================

    /**
     * Opens a new bank account for an existing customer.
     * Generates a unique account number and sets the initial deposit.
     */
    public AccountDto.AccountResponse createAccount(AccountDto.CreateAccountRequest request) {
        log.debug("Creating account for customer ID: {}", request.getCustomerId());

        // Verify the customer exists before creating an account
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer", "id", request.getCustomerId()));

        Account account = new Account();
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getInitialDeposit());
        account.setStatus(Account.AccountStatus.ACTIVE);
        account.setCustomer(customer);

        Account saved = accountRepository.save(account);
        log.info("Account created: {} for customer ID: {}", saved.getAccountNumber(), customer.getId());

        return mapToResponse(saved);
    }

    // ============================================================
    // GET ACCOUNT
    // ============================================================

    @Transactional(readOnly = true)
    public AccountDto.AccountResponse getAccountByNumber(String accountNumber) {
        Account account = findByAccountNumber(accountNumber);
        return mapToResponse(account);
    }

    @Transactional(readOnly = true)
    public Page<AccountDto.AccountResponse> getAccountsByCustomer(Long customerId, Pageable pageable) {
        // Verify customer exists first
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", "id", customerId);
        }
        return accountRepository.findByCustomerId(customerId, pageable)
                .map(this::mapToResponse);
    }

    // ============================================================
    // UPDATE ACCOUNT STATUS
    // ============================================================

    /**
     * Changes account status (e.g., ACTIVE → FROZEN, ACTIVE → CLOSED).
     * Only ADMIN should call this (enforced at controller level via @PreAuthorize).
     */
    public AccountDto.AccountResponse updateAccountStatus(
            String accountNumber, Account.AccountStatus newStatus) {

        Account account = findByAccountNumber(accountNumber);

        // Cannot reactivate a CLOSED account - it's a permanent state
        if (account.getStatus() == Account.AccountStatus.CLOSED) {
            throw new InvalidRequestException("Cannot change status of a CLOSED account");
        }

        account.setStatus(newStatus);
        Account updated = accountRepository.save(account);
        log.info("Account {} status changed to {}", accountNumber, newStatus);

        return mapToResponse(updated);
    }

    // ============================================================
    // INTERNAL HELPERS (package-private so TransactionService can use them)
    // ============================================================

    /**
     * Finds account by account number; throws if not found.
     * Package-private so TransactionService can reuse without duplicating logic.
     */
    Account findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account", "accountNumber", accountNumber));
    }

    /**
     * Validates that an account is ACTIVE before allowing transactions.
     * Throws AccountNotActiveException if the account cannot be used.
     */
    void validateAccountIsActive(Account account) {
        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new AccountNotActiveException(
                    "Account " + account.getAccountNumber() +
                    " is not active. Current status: " + account.getStatus());
        }
    }

    /**
     * Saves account back to DB after balance update.
     * Called by TransactionService after modifying the balance.
     */
    void saveAccount(Account account) {
        accountRepository.save(account);
    }

    // ============================================================
    // PRIVATE: Account number generator
    // ============================================================

    /**
     * Generates a unique 12-digit account number prefixed with "ACC-".
     * Format: ACC-<10-digit-number>
     * Retries if a collision occurs (extremely rare but handled defensively).
     */
    private String generateUniqueAccountNumber() {
        String accountNumber;
        int maxRetries = 5;

        do {
            // Generate a random 10-digit number
            // ThreadLocalRandom is preferred over Math.random() in multi-threaded contexts
            long randomPart = ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L);
            accountNumber = "ACC-" + randomPart;
            maxRetries--;
        } while (accountRepository.existsByAccountNumber(accountNumber) && maxRetries > 0);

        if (maxRetries == 0) {
            // Fallback: use timestamp to guarantee uniqueness
            accountNumber = "ACC-" + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyMMddHHmmssSSS"));
        }

        return accountNumber;
    }

    // ============================================================
    // PRIVATE: Entity → DTO mapping
    // ============================================================

    private AccountDto.AccountResponse mapToResponse(Account account) {
        // Build customer's full name from the lazy-loaded customer entity
        String customerName = account.getCustomer().getFirstName()
                + " " + account.getCustomer().getLastName();

        return new AccountDto.AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getCustomer().getId(),
                customerName,
                account.getCreatedAt()
        );
    }
}
