package com.bank.repository;

import com.bank.entity.BankUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for BankUser entity.
 * Used by Spring Security's UserDetailsService to load user credentials.
 */
@Repository
public interface BankUserRepository extends JpaRepository<BankUser, Long> {

    /** Spring Security calls this method during login to look up the user */
    Optional<BankUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
