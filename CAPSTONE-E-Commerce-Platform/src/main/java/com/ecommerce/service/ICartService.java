package com.ecommerce.service;

import com.ecommerce.model.Cart;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.exception.InsufficientStockException;

import java.util.Optional;

/**
 * SERVICE INTERFACE: Cart Service Contract
 *
 * SOLID PRINCIPLES DEMONSTRATION:
 * - DEPENDENCY INVERSION: High-level modules depend on abstractions, not concretions
 * - INTERFACE SEGREGATION: Focused interface with cart-specific operations only
 *
 * DESIGN PATTERNS:
 * - INTERFACE PATTERN: Defines contract for shopping cart operations
 *
 * This interface enables:
 * - Multiple implementations (in-memory, database, remote service)
 * - Better testability through dependency injection
 * - Loose coupling between service consumers and implementations
 */
public interface ICartService {

    // ===== CART MANAGEMENT =====

    /**
     * Gets or creates a cart for the specified user
     * @param userId The user ID
     * @return The user's cart (existing or newly created)
     */
    Cart getOrCreateCart(String userId);

    /**
     * Gets the cart for the specified user
     * @param userId The user ID
     * @return Optional containing the cart if it exists
     */
    Optional<Cart> getCart(String userId);

    // ===== CART ITEM OPERATIONS =====

    /**
     * Adds an item to the user's cart
     * @param userId The user ID
     * @param productId The product ID to add
     * @param quantity The quantity to add
     * @throws IllegalArgumentException if parameters are invalid
     * @throws com.ecommerce.exception.InsufficientStockException if insufficient stock
     */
    void addItemToCart(String userId, String productId, int quantity);

    /**
     * Removes an item from the user's cart
     * @param userId The user ID
     * @param productId The product ID to remove
     * @return true if item was removed, false if not found
     */
    boolean removeItemFromCart(String userId, String productId);

    /**
     * Updates the quantity of an item in the user's cart
     * @param userId The user ID
     * @param productId The product ID to update
     * @param quantity The new quantity (0 to remove item)
     * @return true if quantity was updated, false if product not in cart
     * @throws IllegalArgumentException if quantity is negative
     * @throws com.ecommerce.exception.InsufficientStockException if insufficient stock
     */
    boolean updateItemQuantity(String userId, String productId, int quantity);

    /**
     * Clears all items from the user's cart
     * @param userId The user ID
     */
    void clearCart(String userId);

    // ===== CART QUERIES =====

    /**
     * Gets the total price of all items in the user's cart
     * @param userId The user ID
     * @return Total cart price
     */
    double getCartTotal(String userId);

    /**
     * Gets the total number of items in the user's cart
     * @param userId The user ID
     * @return Total item count
     */
    int getCartItemCount(String userId);

    /**
     * Checks if the user's cart is empty
     * @param userId The user ID
     * @return true if cart is empty, false otherwise
     */
    boolean isCartEmpty(String userId);

    /**
     * Gets the total number of active carts
     * @return Number of carts with items
     */
    int getCartCount();

    /**
     * Clears all carts
     */
    void clearAllCarts();
}
