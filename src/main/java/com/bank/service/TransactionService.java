package com.bank.service;

import com.bank.dto.AccountDto;
import com.bank.dto.TransactionDto;
import com.bank.entity.Account;
import com.bank.entity.Transaction;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidRequestException;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.TransactionRepository;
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
 * TransactionService handles all financial operations:
 *  - Deposits
 *  - Withdrawals
 *  - Transfers between accounts
 *
 * All methods are @Transactional to ensure atomicity.
 * If any step fails (e.g., saving the second account), the whole transaction rolls back.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService; // Delegates account lookup and validation

    // ============================================================
    // DEPOSIT
    // ============================================================

    /**
     * Deposits money into an account.
     *
     * Steps:
     *  1. Find and validate account
     *  2. Add amount to balance
     *  3. Save account
     *  4. Record transaction
     *
     * @param request contains accountNumber, amount, description
     * @return TransactionDto with details of the deposit
     */
    public TransactionDto deposit(AccountDto.TransactionRequest request) {
        log.debug("Processing deposit of {} to account {}", request.getAmount(), request.getAccountNumber());

        Account account = accountService.findByAccountNumber(request.getAccountNumber());

        // Guard: account must be ACTIVE
        accountService.validateAccountIsActive(account);

        // Credit the account
        BigDecimal newBalance = account.getBalance().add(request.getAmount());
        account.setBalance(newBalance);
        accountService.saveAccount(account);

        // Record the transaction in the DB
        Transaction transaction = buildTransaction(
                account,
                Transaction.TransactionType.DEPOSIT,
                request.getAmount(),
                newBalance,
                request.getDescription(),
                null  // No related account for deposits
        );

        Transaction saved = transactionRepository.save(transaction);
        log.info("Deposit successful: {} to account {}, new balance: {}",
                request.getAmount(), account.getAccountNumber(), newBalance);

        return mapToDto(saved);
    }

    // ============================================================
    // WITHDRAWAL
    // ============================================================

    /**
     * Withdraws money from an account.
     * Validates sufficient funds before debiting.
     */
    public TransactionDto withdraw(AccountDto.TransactionRequest request) {
        log.debug("Processing withdrawal of {} from account {}", request.getAmount(), request.getAccountNumber());

        Account account = accountService.findByAccountNumber(request.getAccountNumber());
        accountService.validateAccountIsActive(account);

        // Guard: cannot withdraw more than available balance
        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException(
                    String.format("Insufficient funds. Available: %.2f, Requested: %.2f",
                            account.getBalance(), request.getAmount()));
        }

        // Debit the account using BigDecimal subtract (exact arithmetic)
        BigDecimal newBalance = account.getBalance().subtract(request.getAmount());
        account.setBalance(newBalance);
        accountService.saveAccount(account);

        Transaction transaction = buildTransaction(
                account,
                Transaction.TransactionType.WITHDRAWAL,
                request.getAmount(),
                newBalance,
                request.getDescription(),
                null
        );

        Transaction saved = transactionRepository.save(transaction);
        log.info("Withdrawal successful: {} from account {}, new balance: {}",
                request.getAmount(), account.getAccountNumber(), newBalance);

        return mapToDto(saved);
    }

    // ============================================================
    // TRANSFER
    // ============================================================

    /**
     * Transfers money between two accounts atomically.
     *
     * This is wrapped in a single @Transactional boundary:
     *  - If debit succeeds but credit fails → entire transaction rolls back
     *  - Ensures money is never "lost" in transit
     *
     * @param request contains fromAccountNumber, toAccountNumber, amount
     * @return TransactionDto representing the debit side of the transfer
     */
    public TransactionDto transfer(AccountDto.TransferRequest request) {
        log.debug("Processing transfer of {} from {} to {}",
                request.getAmount(), request.getFromAccountNumber(), request.getToAccountNumber());

        // Guard: cannot transfer to the same account
        if (request.getFromAccountNumber().equals(request.getToAccountNumber())) {
            throw new InvalidRequestException("Source and destination accounts cannot be the same");
        }

        Account fromAccount = accountService.findByAccountNumber(request.getFromAccountNumber());
        Account toAccount = accountService.findByAccountNumber(request.getToAccountNumber());

        accountService.validateAccountIsActive(fromAccount);
        accountService.validateAccountIsActive(toAccount);

        // Guard: check sufficient funds
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException(
                    String.format("Insufficient funds for transfer. Available: %.2f, Requested: %.2f",
                            fromAccount.getBalance(), request.getAmount()));
        }

        // ---- Debit source account ----
        BigDecimal fromNewBalance = fromAccount.getBalance().subtract(request.getAmount());
        fromAccount.setBalance(fromNewBalance);
        accountService.saveAccount(fromAccount);

        // ---- Credit destination account ----
        BigDecimal toNewBalance = toAccount.getBalance().add(request.getAmount());
        toAccount.setBalance(toNewBalance);
        accountService.saveAccount(toAccount);

        // Record debit transaction on source account
        Transaction debitTxn = buildTransaction(
                fromAccount,
                Transaction.TransactionType.TRANSFER,
                request.getAmount(),
                fromNewBalance,
                "Transfer to " + toAccount.getAccountNumber() +
                        (request.getDescription() != null ? ": " + request.getDescription() : ""),
                toAccount.getId()
        );

        // Record credit transaction on destination account
        Transaction creditTxn = buildTransaction(
                toAccount,
                Transaction.TransactionType.TRANSFER,
                request.getAmount(),
                toNewBalance,
                "Transfer from " + fromAccount.getAccountNumber() +
                        (request.getDescription() != null ? ": " + request.getDescription() : ""),
                fromAccount.getId()
        );

        transactionRepository.save(debitTxn);
        transactionRepository.save(creditTxn);

        log.info("Transfer successful: {} from {} to {}",
                request.getAmount(), fromAccount.getAccountNumber(), toAccount.getAccountNumber());

        return mapToDto(debitTxn);
    }

    // ============================================================
    // QUERY TRANSACTIONS
    // ============================================================

    @Transactional(readOnly = true)
    public Page<TransactionDto> getTransactionsByAccount(String accountNumber, Pageable pageable) {
        Account account = accountService.findByAccountNumber(accountNumber);
        return transactionRepository
                .findByAccountIdOrderByTransactionDateDesc(account.getId(), pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public TransactionDto getTransactionByReference(String referenceNumber) {
        return transactionRepository.findByReferenceNumber(referenceNumber)
                .map(this::mapToDto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction", "referenceNumber", referenceNumber));
    }

    // ============================================================
    // PRIVATE HELPERS
    // ============================================================

    /**
     * Builds a Transaction entity with a unique reference number.
     * Centralizes transaction creation to avoid duplication across deposit/withdraw/transfer.
     */
    private Transaction buildTransaction(Account account,
                                          Transaction.TransactionType type,
                                          BigDecimal amount,
                                          BigDecimal balanceAfter,
                                          String description,
                                          Long relatedAccountId) {
        Transaction txn = new Transaction();
        txn.setReferenceNumber(generateReferenceNumber(type));
        txn.setAccount(account);
        txn.setTransactionType(type);
        txn.setAmount(amount);
        txn.setBalanceAfter(balanceAfter);
        txn.setDescription(description);
        txn.setRelatedAccountId(relatedAccountId);
        txn.setStatus(Transaction.TransactionStatus.SUCCESS);
        return txn;
    }

    /**
     * Generates a unique transaction reference number.
     * Format: DEP-20240312-143052-8472 (TYPE-DATE-TIME-RANDOM)
     * Type prefix makes it human-readable in bank statements.
     */
    private String generateReferenceNumber(Transaction.TransactionType type) {
        String prefix = switch (type) {
            case DEPOSIT    -> "DEP";
            case WITHDRAWAL -> "WDR";
            case TRANSFER   -> "TRF";
        };

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));

        // 4-digit random suffix to handle high-frequency transactions in the same second
        int suffix = ThreadLocalRandom.current().nextInt(1000, 9999);

        return prefix + "-" + timestamp + "-" + suffix;
    }

    /** Maps a Transaction entity to its DTO */
    private TransactionDto mapToDto(Transaction txn) {
        return new TransactionDto(
                txn.getId(),
                txn.getReferenceNumber(),
                txn.getTransactionType(),
                txn.getAmount(),
                txn.getBalanceAfter(),
                txn.getDescription(),
                txn.getAccount().getAccountNumber(),
                txn.getRelatedAccountId(),
                txn.getStatus(),
                txn.getTransactionDate()
        );
    }
}
