package com.bank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** DTOs for Customer API operations */
public class CustomerDto {

    // ============================================================
    // REQUEST DTO: Create or update a customer
    // ============================================================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerRequest {

        @NotBlank(message = "First name is required")
        private String firstName;

        @NotBlank(message = "Last name is required")
        private String lastName;

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        private String email;

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be exactly 10 digits")
        private String phone;

        private String address;
    }

    // ============================================================
    // RESPONSE DTO: Returned when reading customer data
    // ============================================================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerResponse {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String address;
        private LocalDateTime createdAt;
    }
}
