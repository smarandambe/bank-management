package com.bank.service;

import com.bank.dto.CustomerDto;
import com.bank.entity.Customer;
import com.bank.exception.ResourceAlreadyExistsException;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CustomerService handles all business logic for customer management.
 *
 * @Transactional on class means all public methods participate in a transaction.
 * readOnly = true on read methods optimizes performance (no dirty checking).
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;

    // ============================================================
    // CREATE CUSTOMER
    // ============================================================

    /**
     * Registers a new customer after checking for duplicate email/phone.
     *
     * @param request DTO containing customer details
     * @return saved customer as a response DTO
     * @throws ResourceAlreadyExistsException if email or phone already exists
     */
    public CustomerDto.CustomerResponse createCustomer(CustomerDto.CustomerRequest request) {
        log.debug("Creating customer with email: {}", request.getEmail());

        // Validate uniqueness before saving to give a clear error (not a DB constraint error)
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException(
                    "Customer with email '" + request.getEmail() + "' already exists");
        }

        if (customerRepository.existsByPhone(request.getPhone())) {
            throw new ResourceAlreadyExistsException(
                    "Customer with phone '" + request.getPhone() + "' already exists");
        }

        // Map DTO → Entity
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        Customer saved = customerRepository.save(customer);
        log.info("Customer created with ID: {}", saved.getId());

        return mapToResponse(saved);
    }

    // ============================================================
    // GET CUSTOMER BY ID
    // ============================================================

    @Transactional(readOnly = true)
    public CustomerDto.CustomerResponse getCustomerById(Long id) {
        Customer customer = findCustomerById(id);
        return mapToResponse(customer);
    }

    // ============================================================
    // GET ALL CUSTOMERS (PAGINATED)
    // ============================================================

    @Transactional(readOnly = true)
    public Page<CustomerDto.CustomerResponse> getAllCustomers(Pageable pageable) {
        // Page.map() transforms each element without loading all data into memory
        return customerRepository.findAll(pageable).map(this::mapToResponse);
    }

    // ============================================================
    // UPDATE CUSTOMER
    // ============================================================

    public CustomerDto.CustomerResponse updateCustomer(Long id, CustomerDto.CustomerRequest request) {
        Customer customer = findCustomerById(id);

        // Check if new email is already taken by ANOTHER customer
        if (!customer.getEmail().equals(request.getEmail())
                && customerRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException(
                    "Email '" + request.getEmail() + "' is already in use");
        }

        // Check if new phone is already taken by ANOTHER customer
        if (!customer.getPhone().equals(request.getPhone())
                && customerRepository.existsByPhone(request.getPhone())) {
            throw new ResourceAlreadyExistsException(
                    "Phone '" + request.getPhone() + "' is already in use");
        }

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        Customer updated = customerRepository.save(customer);
        log.info("Customer updated: ID={}", updated.getId());

        return mapToResponse(updated);
    }

    // ============================================================
    // DELETE CUSTOMER
    // ============================================================

    public void deleteCustomer(Long id) {
        Customer customer = findCustomerById(id);
        customerRepository.delete(customer);
        log.info("Customer deleted: ID={}", id);
    }

    // ============================================================
    // PRIVATE HELPERS
    // ============================================================

    /**
     * Looks up a Customer by ID, throwing a meaningful exception if not found.
     * Centralizes the "customer not found" logic used by multiple methods.
     */
    private Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }

    /**
     * Maps a Customer entity to a CustomerResponse DTO.
     * Keeps the service layer decoupled from the API response format.
     */
    private CustomerDto.CustomerResponse mapToResponse(Customer customer) {
        return new CustomerDto.CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getCreatedAt()
        );
    }
}
