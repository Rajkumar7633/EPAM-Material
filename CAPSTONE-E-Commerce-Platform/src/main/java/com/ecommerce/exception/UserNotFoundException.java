package com.ecommerce.exception;

/**
 * Exception thrown when a requested user is not found.
 * Extends IllegalArgumentException so callers can continue catching
 * IllegalArgumentException while preserving a domain-specific type.
 */
public class UserNotFoundException extends IllegalArgumentException {

    /**
     * Constructor with message
     * 
     * @param message Error message
     */
    public UserNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause
     * 
     * @param message Error message
     * @param cause   Root cause
     */
    public UserNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
