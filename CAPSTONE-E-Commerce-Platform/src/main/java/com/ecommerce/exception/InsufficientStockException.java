package com.ecommerce.exception;

/**
 * Exception thrown when there is insufficient stock for a product.
 * Extends IllegalArgumentException to retain backward compatibility with tests
 * and callers that assert or catch IllegalArgumentException.
 */
public class InsufficientStockException extends IllegalArgumentException {

    /**
     * Constructor with message
     * 
     * @param message Error message
     */
    public InsufficientStockException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause
     * 
     * @param message Error message
     * @param cause   Root cause
     */
    public InsufficientStockException(String message, Throwable cause) {
        super(message, cause);
    }
}
