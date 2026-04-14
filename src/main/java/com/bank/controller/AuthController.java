package com.bank.controller;

import com.bank.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController - handles user authentication-related endpoints.
 * Base URL: /api/auth
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ============================================================
    // POST /api/auth/register
    // Register a new bank staff user
    // Public endpoint (for initial setup; restrict in production)
    // ============================================================

    /**
     * Request DTO defined inline as a Java record for brevity.
     * Bean validation annotations work on records the same as on classes.
     */
    public record RegisterRequest(
            @NotBlank(message = "Username is required")
            @Size(min = 3, max = 50, message = "Username must be 3-50 characters")
            String username,

            @NotBlank(message = "Password is required")
            @Size(min = 6, message = "Password must be at least 6 characters")
            String password,

            @NotBlank(message = "Role is required")
            String role
    ) {}

    @PostMapping("/register")
    public ResponseEntity<AuthService.RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthService.RegisterRequest serviceRequest =
                new AuthService.RegisterRequest(request.username(), request.password(), request.role());

        AuthService.RegisterResponse response = authService.registerUser(serviceRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================================================
    // GET /api/auth/me
    // Returns info about the currently authenticated user.
    // @AuthenticationPrincipal injects the logged-in UserDetails.
    // ============================================================

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        // Return basic info - never return the password hash
        return ResponseEntity.ok(java.util.Map.of(
                "username", userDetails.getUsername(),
                "roles", userDetails.getAuthorities()
        ));
    }

    // ============================================================
    // POST /api/auth/logout (informational)
    // HTTP Basic has no server-side session, so "logout" just
    // tells the client to clear the Authorization header.
    // ============================================================

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        return ResponseEntity.ok("Logout successful. Please clear your Authorization header.");
    }
}
