package com.ecommerce.exception;

/**
 * Exception thrown when a requested product is not found.
 * Extends IllegalArgumentException to remain unchecked while retaining
 * a domain-specific type for clearer error handling.
 */
public class ProductNotFoundException extends IllegalArgumentException {

    /**
     * Constructor with message
     * 
     * @param message Error message
     */
    public ProductNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause
     * 
     * @param message Error message
     * @param cause   Root cause
     */
    public ProductNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
