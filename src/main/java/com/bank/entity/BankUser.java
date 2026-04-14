package com.bank.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * BankUser entity stores login credentials for the bank staff/admin.
 * This entity is used by Spring Security for authentication.
 * Roles are stored as a plain String (e.g., "ROLE_ADMIN", "ROLE_USER")
 * instead of a separate table/collection to keep things simple.
 */
@Entity
@Table(name = "bank_users",
        uniqueConstraints = @UniqueConstraint(columnNames = "username"))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BankUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username is required")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /** Password is stored as a BCrypt hash - never plain text */
    @NotBlank(message = "Password is required")
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * Role stored as a single string to avoid using a collection/Set.
     * Spring Security expects roles prefixed with "ROLE_".
     * Example values: "ROLE_ADMIN", "ROLE_TELLER", "ROLE_VIEWER"
     */
    @Column(name = "role", nullable = false, length = 30)
    private String role;

    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
