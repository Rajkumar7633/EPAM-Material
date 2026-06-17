package com.ecommerce.model;

import java.util.Objects;

/**
 * Represents an item in the shopping cart.
 *
 * DESIGN PATTERN: Value Object Pattern
 * - Immutable product reference
 * - Mutable quantity (can be updated)
 * - Represents a single line item in cart
 *
 * OOP PRINCIPLES:
 * - Encapsulation: Private fields with controlled access
 * - Data Validation: Quantity validation in constructor and setters
 * - Immutability: Product reference cannot change (composition)
 *
 * BUSINESS RULES:
 * - Quantity must be positive integer
 * - Product reference is immutable (cannot change product in cart item)
 * - Price calculations based on current product price
 * - Stock validation delegated to service layer
 *
 * CALCULATIONS:
 * - Unit Price: From associated Product object
 * - Total Price: unitPrice * quantity
 * - Supports quantity updates with validation
 */
public class CartItem {
    // IMMUTABLE: Product cannot be changed once cart item is created
    private final Product product;

    // MUTABLE: Quantity can be updated
    private int quantity;

    /**
     * CONSTRUCTOR: Creates cart item with product and quantity
     *
     * BUSINESS RULES VALIDATION:
     * - Product cannot be null
     * - Quantity must be positive
     *
     * @param product The product to add to cart
     * @param quantity The quantity of the product
     * @throws IllegalArgumentException if validation fails
     */
    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.product = product;
        this.quantity = quantity;
    }

    // Getters
    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getProductId() {
        return product.getId();
    }

    public String getProductName() {
        return product.getName();
    }

    public double getUnitPrice() {
        return product.getPrice();
    }

    /**
     * Calculates total price for this cart item
     * @return Total price (unit price * quantity)
     */
    public double getTotalPrice() {
        return product.getPrice() * quantity;
    }

    // Setters
    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.quantity = quantity;
    }

    /**
     * Increases quantity by specified amount
     * @param amount Amount to add
     */
    public void increaseQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.quantity += amount;
    }

    /**
     * Decreases quantity by specified amount
     * @param amount Amount to subtract
     */
    public void decreaseQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amount >= this.quantity) {
            throw new IllegalArgumentException("Cannot decrease quantity below 1");
        }
        this.quantity -= amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;
        return Objects.equals(product.getId(), cartItem.product.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(product.getId());
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "product=" + product.getName() +
                ", quantity=" + quantity +
                ", unitPrice=" + product.getPrice() +
                ", totalPrice=" + getTotalPrice() +
                '}';
    }
}
