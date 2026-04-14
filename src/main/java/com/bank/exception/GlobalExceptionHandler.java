package com.bank.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;

/**
 * Global Exception Handler - catches exceptions thrown anywhere in the app
 * and converts them into structured JSON error responses.
 *
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody
 * It intercepts all exceptions from all @RestController classes.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ============================================================
    // INNER CLASS: Standard error response structure
    // ============================================================
    @Data
    @AllArgsConstructor
    public static class ErrorResponse {
        private LocalDateTime timestamp;
        private int status;
        private String error;
        private String message;
        private String path;
    }

    // ============================================================
    // HELPER: builds a consistent ErrorResponse entity
    // ============================================================
    private ResponseEntity<ErrorResponse> buildError(HttpStatus status, String message, WebRequest request) {
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                // Extract path from request description like "uri=/api/accounts/1"
                request.getDescription(false).replace("uri=", "")
        );
        return new ResponseEntity<>(error, status);
    }

    // ============================================================
    // HANDLER: Resource not found (404)
    // ============================================================
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex, WebRequest request) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // ============================================================
    // HANDLER: Duplicate resource (409 Conflict)
    // ============================================================
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyExists(
            ResourceAlreadyExistsException ex, WebRequest request) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // ============================================================
    // HANDLER: Insufficient funds (400)
    // ============================================================
    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientFunds(
            InsufficientFundsException ex, WebRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // ============================================================
    // HANDLER: Account not active (422)
    // ============================================================
    @ExceptionHandler(AccountNotActiveException.class)
    public ResponseEntity<ErrorResponse> handleAccountNotActive(
            AccountNotActiveException ex, WebRequest request) {
        return buildError(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request);
    }

    // ============================================================
    // HANDLER: Invalid request (400)
    // ============================================================
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            InvalidRequestException ex, WebRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // ============================================================
    // HANDLER: Bean Validation failures (@Valid annotation errors)
    // Triggered when @RequestBody validation fails
    // ============================================================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, WebRequest request) {

        // Build a comma-separated list of all field validation errors
        // BindingResult contains all FieldError objects from the validation
        StringBuilder errors = new StringBuilder();
        ex.getBindingResult().getFieldErrors().forEach(fieldError ->
                errors.append(fieldError.getField())
                      .append(": ")
                      .append(fieldError.getDefaultMessage())
                      .append("; ")
        );
        return buildError(HttpStatus.BAD_REQUEST, errors.toString().trim(), request);
    }

    // ============================================================
    // HANDLER: Constraint Violation from database-level validation
    // ============================================================
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, WebRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // ============================================================
    // HANDLER: Access Denied (403) - Spring Security
    // Triggered when an authenticated user lacks required roles
    // ============================================================
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex, WebRequest request) {
        return buildError(HttpStatus.FORBIDDEN, "Access denied: " + ex.getMessage(), request);
    }

    // ============================================================
    // HANDLER: Catch-all for any unexpected exceptions (500)
    // ============================================================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, WebRequest request) {
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please contact support.",
                request
        );
    }
}
