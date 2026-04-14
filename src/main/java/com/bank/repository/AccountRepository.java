package com.bank.repository;

import com.bank.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Repository for Account entity.
 * Custom queries use JPQL (Java Persistence Query Language), not raw SQL,
 * which means they work with any supported database.
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    /**
     * Pageable allows paginated results - useful for customer account listings.
     * Returns Page<Account> which includes total count, page info, etc.
     */
    Page<Account> findByCustomerId(Long customerId, Pageable pageable);

    /**
     * @Modifying marks this as a DML (UPDATE/DELETE) query, not a SELECT.
     * Required when using @Query for writes.
     * The update is applied directly in the database without loading the entity.
     */
    @Modifying
    @Query("UPDATE Account a SET a.balance = :balance WHERE a.id = :id")
    int updateBalance(@Param("id") Long id, @Param("balance") BigDecimal balance);
}
