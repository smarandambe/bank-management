package com.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Bank Management System.
 *
 * @SpringBootApplication combines:
 *   - @Configuration: marks this as a config class
 *   - @EnableAutoConfiguration: enables Spring Boot auto-config
 *   - @ComponentScan: scans components in this package and below
 */
@SpringBootApplication
public class BankManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankManagementApplication.class, args);
        System.out.println("✅ Bank Management System Started Successfully!");
    }
}
