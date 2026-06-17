package com.epam.inventory.exception;

/**
 * Thrown when a product referenced by an inventory item does not exist in ProductService.
 * Maps to HTTP 404 Not Found in {@link GlobalExceptionHandler}.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }
}
