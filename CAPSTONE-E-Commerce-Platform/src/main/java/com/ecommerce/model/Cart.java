package com.ecommerce.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a shopping cart for a user in the e-commerce platform.
 *
 * DESIGN PATTERN: Repository Pattern (In-memory storage)
 * - Manages collection of CartItem objects
 * - Provides CRUD operations for cart management
 * - Encapsulates cart business logic
 *
 * OOP PRINCIPLES:
 * - Encapsulation: Private fields with controlled access
 * - Data Integrity: Validation of operations and state
 * - Immutability: userId is final (cart ownership cannot change)
 *
 * COLLECTIONS USAGE:
 * - HashMap: O(1) access to cart items by productId
 * - Stream API: Functional operations for calculations
 * - Unmodifiable views: Prevents external modification
 *
 * BUSINESS RULES:
 * - One cart per user
 * - Items identified by productId (no duplicates)
 * - Quantity validation (positive integers)
 * - Stock validation delegated to service layer
 */
public class Cart {
    // IMMUTABLE: Cart ownership cannot change after creation
    private final String userId;

    // INTERNAL STORAGE: HashMap for O(1) product lookup
    private final Map<String, CartItem> items; // productId -> CartItem

    /**
     * CONSTRUCTOR: Creates empty cart for user
     *
     * @param userId The ID of the user owning this cart
     * @throws IllegalArgumentException if userId is null or empty
     */
    public Cart(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        this.userId = userId;
        this.items = new HashMap<>();
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    /**
     * Gets all cart items
     * @return Unmodifiable list of cart items
     */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    /**
     * Gets cart item by product ID
     * @param productId Product ID
     * @return Optional containing cart item if found
     */
    public Optional<CartItem> getItem(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(items.get(productId));
    }

    /**
     * Adds a product to the cart
     * @param product Product to add
     * @param quantity Quantity to add
     */
    public void addItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        String productId = product.getId();
        CartItem existingItem = items.get(productId);

        if (existingItem != null) {
            existingItem.increaseQuantity(quantity);
        } else {
            items.put(productId, new CartItem(product, quantity));
        }
    }

    /**
     * Removes a product from the cart
     * @param productId Product ID to remove
     * @return true if removed, false if not found
     */
    public boolean removeItem(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return false;
        }
        return items.remove(productId) != null;
    }

    /**
     * Updates quantity of a product in cart
     * @param productId Product ID
     * @param quantity New quantity
     * @return true if updated, false if product not in cart
     */
    public boolean updateItemQuantity(String productId, int quantity) {
        if (productId == null || productId.trim().isEmpty()) {
            return false;
        }
        if (quantity <= 0) {
            return removeItem(productId);
        }

        CartItem item = items.get(productId);
        if (item != null) {
            item.setQuantity(quantity);
            return true;
        }
        return false;
    }

    /**
     * Clears all items from cart
     */
    public void clear() {
        items.clear();
    }

    /**
     * Checks if cart is empty
     * @return true if cart has no items
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Gets total number of items in cart
     * @return Total item count
     */
    public int getTotalItemCount() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Gets total price of all items in cart
     * @return Total price
     */
    public double getTotalPrice() {
        return items.values().stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }

    /**
     * Gets number of distinct products in cart
     * @return Number of different products
     */
    public int getProductCount() {
        return items.size();
    }

    @Override
    public String toString() {
        return "Cart{" +
                "userId='" + userId + '\'' +
                ", itemCount=" + getTotalItemCount() +
                ", totalPrice=" + getTotalPrice() +
                ", products=" + items.keySet() +
                '}';
    }
}
