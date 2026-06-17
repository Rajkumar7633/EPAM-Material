package com.ecommerce.service;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.model.Cart;
import com.ecommerce.model.Product;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * SERVICE LAYER: Cart Service Implementation
 *
 * SOLID PRINCIPLES DEMONSTRATION:
 * - SINGLE RESPONSIBILITY: Handles only cart-related business logic
 * - DEPENDENCY INVERSION: Depends on ProductService and ICartService
 * abstractions
 * - INTERFACE SEGREGATION: Implements focused ICartService interface
 *
 * DESIGN PATTERNS:
 * - Repository Pattern: In-memory cart storage
 * - Service Layer Pattern: Business logic encapsulation
 * - Dependency Injection: ProductService injected for validation
 *
 * BUSINESS RULES ENFORCED:
 * - One cart per user
 * - Stock validation before adding items
 * - Quantity validation (positive integers)
 * - Product existence validation
 * - Cart isolation (users cannot access other carts)
 *
 * DEPENDENCIES:
 * - ProductService: For product validation and stock checking
 * - Cart Model: For cart data structure
 * - Product Model: For product information
 *
 * JAVA 8 FEATURES:
 * - Optional: For null-safe cart operations
 * - Stream API: Used in cart calculations (in Cart model)
 */
public class CartService implements ICartService {

    // DATA STORAGE: User carts indexed by userId
    private final Map<String, Cart> carts; // userId -> Cart

    // DEPENDENCY: Injected for product validation
    private final IProductService productService;

    /**
     * CONSTRUCTOR: Dependency injection of ProductService
     *
     * DEPENDENCY INVERSION: High-level module depends on abstraction
     * NULL SAFETY: Validates required dependency
     *
     * @param productService Service for product validation and stock checking
     * @throws IllegalArgumentException if productService is null
     */
    public CartService(IProductService productService) {
        if (productService == null) {
            throw new IllegalArgumentException("ProductService cannot be null");
        }
        this.productService = productService;
        this.carts = new HashMap<>();
    }

    /**
     * Gets or creates a cart for a user
     * 
     * @param userId User ID
     * @return User's cart
     */
    public Cart getOrCreateCart(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        return carts.computeIfAbsent(userId, Cart::new);
    }

    /**
     * Gets a user's cart
     * 
     * @param userId User ID
     * @return Optional containing cart if exists
     */
    public Optional<Cart> getCart(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(carts.get(userId));
    }

    /**
     * Adds an item to user's cart
     * 
     * @param userId    User ID
     * @param productId Product ID
     * @param quantity  Quantity to add
     * @throws IllegalArgumentException if product not found or insufficient stock
     */
    public void addItemToCart(String userId, String productId, int quantity)
            throws ProductNotFoundException, InsufficientStockException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be null or empty");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        // Validate product exists
        Optional<Product> productOpt = productService.getProductById(productId);
        if (productOpt.isEmpty()) {
            throw new ProductNotFoundException("Product not found: " + productId);
        }

        Product product = productOpt.get();

        // Check stock availability
        int currentCartQuantity = getCart(userId)
                .map(cart -> cart.getItem(productId).map(item -> item.getQuantity()).orElse(0))
                .orElse(0);

        if (product.getStock() < currentCartQuantity + quantity) {
            throw new InsufficientStockException("Insufficient stock available for product: " + product.getName());
        }

        Cart cart = getOrCreateCart(userId);
        cart.addItem(product, quantity);
    }

    /**
     * Removes an item from user's cart
     * 
     * @param userId    User ID
     * @param productId Product ID
     * @return true if removed, false if not found
     */
    public boolean removeItemFromCart(String userId, String productId) {
        if (userId == null || userId.trim().isEmpty()) {
            return false;
        }
        Optional<Cart> cartOpt = getCart(userId);
        return cartOpt.isPresent() && cartOpt.get().removeItem(productId);
    }

    /**
     * Updates quantity of an item in user's cart
     * 
     * @param userId    User ID
     * @param productId Product ID
     * @param quantity  New quantity
     * @return true if updated, false if product not in cart
     * @throws IllegalArgumentException if insufficient stock
     */
    public boolean updateItemQuantity(String userId, String productId, int quantity)
            throws InsufficientStockException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be null or empty");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        Optional<Cart> cartOpt = getCart(userId);
        if (cartOpt.isEmpty()) {
            return false;
        }

        Cart cart = cartOpt.get();

        if (quantity == 0) {
            return cart.removeItem(productId);
        }

        // Check stock availability
        Optional<Product> productOpt = productService.getProductById(productId);
        if (productOpt.isEmpty()) {
            return false;
        }

        Product product = productOpt.get();
        if (product.getStock() < quantity) {
            throw new InsufficientStockException("Insufficient stock available for product: " + product.getName());
        }

        return cart.updateItemQuantity(productId, quantity);
    }

    /**
     * Clears user's cart
     * 
     * @param userId User ID
     */
    public void clearCart(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return;
        }
        Optional<Cart> cartOpt = getCart(userId);
        cartOpt.ifPresent(Cart::clear);
    }

    /**
     * Gets total price of user's cart
     * 
     * @param userId User ID
     * @return Total price, 0.0 if cart doesn't exist or is empty
     */
    public double getCartTotal(String userId) {
        return getCart(userId)
                .map(Cart::getTotalPrice)
                .orElse(0.0);
    }

    /**
     * Gets total item count in user's cart
     * 
     * @param userId User ID
     * @return Total item count, 0 if cart doesn't exist or is empty
     */
    public int getCartItemCount(String userId) {
        return getCart(userId)
                .map(Cart::getTotalItemCount)
                .orElse(0);
    }

    /**
     * Checks if user's cart is empty
     * 
     * @param userId User ID
     * @return true if cart doesn't exist or is empty
     */
    public boolean isCartEmpty(String userId) {
        return getCart(userId)
                .map(Cart::isEmpty)
                .orElse(true);
    }

    /**
     * Gets total number of carts with items
     * 
     * @return Number of carts with items
     */
    public int getCartCount() {
        return (int) carts.values().stream()
                .filter(cart -> !cart.isEmpty())
                .count();
    }

    /**
     * Clears all carts (useful for testing)
     */
    public void clearAllCarts() {
        carts.clear();
    }
}
