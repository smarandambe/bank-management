package com.bank.config;

import com.bank.entity.BankUser;
import com.bank.repository.BankUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security Configuration using HTTP Basic Authentication.
 * No JWT is used - credentials are sent with each request via Basic Auth header.
 *
 * @EnableWebSecurity: activates Spring Security's web security support
 * @EnableMethodSecurity: allows @PreAuthorize / @Secured on individual methods
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final BankUserRepository bankUserRepository;

    // ============================================================
    // BEAN: Password encoder using BCrypt hashing algorithm
    // BCrypt automatically handles salting, making brute-force attacks expensive.
    // Strength parameter (default 10) controls cost factor (higher = slower = safer)
    // ============================================================
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // strength 12 = ~300ms per hash
    }

    // ============================================================
    // BEAN: UserDetailsService implementation
    // Spring Security calls this during login to load user by username.
    // We load from the database via BankUserRepository.
    // ============================================================
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            // Look up user in DB; throw standard Spring Security exception if not found
            BankUser bankUser = bankUserRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "User not found: " + username));

            // Convert our BankUser entity into Spring Security's UserDetails contract.
            // User.builder() is a Spring Security utility class (not our entity).
            return User.builder()
                    .username(bankUser.getUsername())
                    .password(bankUser.getPassword())     // BCrypt hash from DB
                    .roles(bankUser.getRole()             // strips "ROLE_" prefix if present
                            .replace("ROLE_", ""))
                    .disabled(!bankUser.isEnabled())
                    .build();
        };
    }

    // ============================================================
    // BEAN: DaoAuthenticationProvider
    // Wires together UserDetailsService + PasswordEncoder so Spring
    // Security knows HOW to authenticate users (load from DB, verify BCrypt).
    // ============================================================
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ============================================================
    // BEAN: AuthenticationManager - used for programmatic authentication
    // (e.g., in the register endpoint to log user in after creation)
    // ============================================================
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ============================================================
    // BEAN: Security Filter Chain - defines URL authorization rules
    // Spring Security processes rules top-to-bottom; first match wins.
    // ============================================================
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for REST APIs - CSRF is for browser-based form submissions.
            // REST clients (Postman, mobile apps) don't use cookies for sessions, so CSRF isn't needed.
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                // Public endpoints - no login required
                .requestMatchers("/api/auth/register").permitAll()
                .requestMatchers("/actuator/health").permitAll()

                // Admin-only: can delete customers, close accounts, manage users
                .requestMatchers(HttpMethod.DELETE, "/api/customers/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/accounts/**").hasRole("ADMIN")
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // Tellers and Admins: can perform transactions
                .requestMatchers("/api/transactions/**").hasAnyRole("ADMIN", "TELLER")

                // Read access for all authenticated users (ADMIN, TELLER, VIEWER)
                .requestMatchers(HttpMethod.GET, "/api/customers/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/accounts/**").authenticated()

                // Create/Update customers and accounts: ADMIN and TELLER
                .requestMatchers(HttpMethod.POST, "/api/customers/**").hasAnyRole("ADMIN", "TELLER")
                .requestMatchers(HttpMethod.PUT, "/api/customers/**").hasAnyRole("ADMIN", "TELLER")
                .requestMatchers(HttpMethod.POST, "/api/accounts/**").hasAnyRole("ADMIN", "TELLER")
                .requestMatchers(HttpMethod.PUT, "/api/accounts/**").hasAnyRole("ADMIN", "TELLER")

                // All other requests must be authenticated
                .anyRequest().authenticated()
            )

            // Enable HTTP Basic Auth - credentials sent as Base64 in "Authorization" header.
            // Example header: Authorization: Basic YWRtaW46cGFzc3dvcmQ=
            .httpBasic(Customizer.withDefaults())

            // Register our custom authentication provider
            .authenticationProvider(authenticationProvider());

        return http.build();
    }
}
