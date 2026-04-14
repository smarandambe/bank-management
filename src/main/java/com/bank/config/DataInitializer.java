package com.bank.config;

import com.bank.entity.BankUser;
import com.bank.repository.BankUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * DataInitializer seeds the database with default users on startup.
 * CommandLineRunner runs after the Spring context is fully loaded.
 * This ensures the app is usable immediately without manual DB inserts.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final BankUserRepository bankUserRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Seeds default admin and teller accounts if they don't already exist.
     * Passwords are BCrypt-hashed before storage.
     */
    @Bean
    public CommandLineRunner seedDefaultUsers() {
        return args -> {

            // Seed ADMIN user
            if (!bankUserRepository.existsByUsername("admin")) {
                BankUser admin = new BankUser();
                admin.setUsername("admin");
                // passwordEncoder.encode() produces a BCrypt hash like:
                // $2a$12$eImiTXuWVxfM37uY4JANj...
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ROLE_ADMIN");
                admin.setEnabled(true);
                bankUserRepository.save(admin);
                log.info("✅ Default ADMIN user created: username=admin, password=admin123");
            }

            // Seed TELLER user
            if (!bankUserRepository.existsByUsername("teller")) {
                BankUser teller = new BankUser();
                teller.setUsername("teller");
                teller.setPassword(passwordEncoder.encode("teller123"));
                teller.setRole("ROLE_TELLER");
                teller.setEnabled(true);
                bankUserRepository.save(teller);
                log.info("✅ Default TELLER user created: username=teller, password=teller123");
            }

            // Seed VIEWER user
            if (!bankUserRepository.existsByUsername("viewer")) {
                BankUser viewer = new BankUser();
                viewer.setUsername("viewer");
                viewer.setPassword(passwordEncoder.encode("viewer123"));
                viewer.setRole("ROLE_VIEWER");
                viewer.setEnabled(true);
                bankUserRepository.save(viewer);
                log.info("✅ Default VIEWER user created: username=viewer, password=viewer123");
            }
        };
    }
}
