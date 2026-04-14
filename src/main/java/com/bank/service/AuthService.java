package com.bank.service;

import com.bank.entity.BankUser;
import com.bank.exception.InvalidRequestException;
import com.bank.exception.ResourceAlreadyExistsException;
import com.bank.repository.BankUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthService handles user registration (creating new bank staff accounts).
 * Only ADMIN users should be able to call registerUser in production.
 * The "register" endpoint is public only for the first-time setup.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final BankUserRepository bankUserRepository;
    private final PasswordEncoder passwordEncoder;

    // DTO for registration request
    public record RegisterRequest(String username, String password, String role) {}

    // DTO for registration response
    public record RegisterResponse(Long id, String username, String role) {}

    /**
     * Registers a new bank system user (staff account).
     *
     * @param request contains username, plain-text password, and role
     * @return RegisterResponse with the created user's ID, username, and role
     * @throws ResourceAlreadyExistsException if username is taken
     * @throws InvalidRequestException if the role is not a valid bank role
     */
    public RegisterResponse registerUser(RegisterRequest request) {
        if (bankUserRepository.existsByUsername(request.username())) {
            throw new ResourceAlreadyExistsException(
                    "Username '" + request.username() + "' is already taken");
        }

        // Validate role - only allow known bank roles
        String role = request.role().toUpperCase();
        if (!role.equals("ROLE_ADMIN") && !role.equals("ROLE_TELLER") && !role.equals("ROLE_VIEWER")) {
            throw new InvalidRequestException(
                    "Invalid role. Allowed roles: ROLE_ADMIN, ROLE_TELLER, ROLE_VIEWER");
        }

        BankUser user = new BankUser();
        user.setUsername(request.username());

        // IMPORTANT: Always hash passwords - never store plain text
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setEnabled(true);

        BankUser saved = bankUserRepository.save(user);
        log.info("New bank user registered: username={}, role={}", saved.getUsername(), saved.getRole());

        return new RegisterResponse(saved.getId(), saved.getUsername(), saved.getRole());
    }
}
