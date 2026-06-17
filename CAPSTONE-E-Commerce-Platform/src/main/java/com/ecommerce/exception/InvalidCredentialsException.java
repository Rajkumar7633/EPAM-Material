package com.ecommerce.exception;

/**
 * Exception thrown when user authentication fails due to invalid credentials.
 * Custom exception for better error handling in user authentication.
 */
public class InvalidCredentialsException extends Exception {

    /**
     * Constructor with message
     * @param message Error message
     */
    public InvalidCredentialsException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause
     * @param message Error message
     * @param cause Root cause
     */
    public InvalidCredentialsException(String message, Throwable cause) {
        super(message, cause);
    }
}
