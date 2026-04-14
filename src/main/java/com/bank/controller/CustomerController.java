package com.bank.controller;

import com.bank.dto.CustomerDto;
import com.bank.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * CustomerController exposes REST endpoints for customer management.
 *
 * Base URL: /api/customers
 *
 * @RestController = @Controller + @ResponseBody (auto-serializes returns to JSON)
 * @RequestMapping sets the base path for all endpoints in this controller
 */
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    // ============================================================
    // POST /api/customers
    // Create a new customer
    // Accessible by: ADMIN, TELLER
    // ============================================================

    /**
     * @Valid triggers bean validation on the @RequestBody.
     * If validation fails, MethodArgumentNotValidException is thrown
     * and handled by GlobalExceptionHandler.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TELLER')")
    public ResponseEntity<CustomerDto.CustomerResponse> createCustomer(
            @Valid @RequestBody CustomerDto.CustomerRequest request) {

        CustomerDto.CustomerResponse response = customerService.createCustomer(request);
        // Return 201 Created with the created customer in the body
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================================================
    // GET /api/customers/{id}
    // Get customer by ID
    // Accessible by: All authenticated users
    // ============================================================

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDto.CustomerResponse> getCustomer(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    // ============================================================
    // GET /api/customers?page=0&size=10&sort=firstName,asc
    // Get all customers (paginated)
    // @PageableDefault sets default: page 0, size 10
    // ============================================================

    @GetMapping
    public ResponseEntity<Page<CustomerDto.CustomerResponse>> getAllCustomers(
            @PageableDefault(size = 10, sort = "lastName") Pageable pageable) {

        return ResponseEntity.ok(customerService.getAllCustomers(pageable));
    }

    // ============================================================
    // PUT /api/customers/{id}
    // Update customer details
    // Accessible by: ADMIN, TELLER
    // ============================================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TELLER')")
    public ResponseEntity<CustomerDto.CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerDto.CustomerRequest request) {

        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    // ============================================================
    // DELETE /api/customers/{id}
    // Delete customer
    // Accessible by: ADMIN only (also enforced in SecurityConfig)
    // ============================================================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        // Return 204 No Content - successful delete with no response body
        return ResponseEntity.noContent().build();
    }
}
