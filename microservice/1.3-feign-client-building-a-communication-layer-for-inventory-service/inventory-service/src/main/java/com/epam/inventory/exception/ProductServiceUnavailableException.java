package com.epam.inventory.exception;

/**
 * Thrown when ProductService is unreachable or the circuit breaker is open.
 * Maps to HTTP 503 Service Unavailable in {@link GlobalExceptionHandler}.
 */
public class ProductServiceUnavailableException extends RuntimeException {

    public ProductServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
