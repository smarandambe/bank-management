package com.bank.repository;

import com.bank.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Customer entity.
 * JpaRepository<Customer, Long> provides:
 *   - save(), findById(), findAll(), deleteById(), count(), etc.
 * Spring Data JPA generates the SQL automatically from method names.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Spring Data derives SQL from method name:
     * SELECT * FROM customers WHERE email = ?
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Custom JPQL query - checks existence without loading the full entity.
     * More efficient than findByEmail(...).isPresent()
     */
    @Query("SELECT COUNT(c) > 0 FROM Customer c WHERE c.email = :email")
    boolean existsByEmail(@Param("email") String email);

    boolean existsByPhone(String phone);
}
