package com.ecommerce.service;

import com.ecommerce.model.Order;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * SERVICE INTERFACE: Order Service Contract
 *
 * SOLID PRINCIPLES DEMONSTRATION:
 * - DEPENDENCY INVERSION: High-level modules depend on abstractions, not concretions
 * - INTERFACE SEGREGATION: Focused interface with order-specific operations only
 *
 * DESIGN PATTERNS:
 * - INTERFACE PATTERN: Defines contract for order management operations
 *
 * This interface enables:
 * - Multiple implementations (in-memory, database, remote service)
 * - Better testability through dependency injection
 * - Loose coupling between service consumers and implementations
 */
public interface IOrderService {

    // ===== ORDER OPERATIONS =====

    /**
     * Places an order from the user's cart
     * @param userId The user ID placing the order
     * @return The created order
     * @throws com.ecommerce.exception.InsufficientStockException if insufficient stock
     * @throws IllegalArgumentException if user has no cart or cart is empty
     */
    Order placeOrder(String userId) throws com.ecommerce.exception.InsufficientStockException;

    /**
     * Retrieves an order by ID
     * @param orderId The order ID
     * @return Optional containing the order if found
     */
    Optional<Order> getOrderById(String orderId);

    /**
     * Gets the order history for a user
     * @param userId The user ID
     * @return List of user's orders
     */
    List<Order> getUserOrderHistory(String userId);

    /**
     * Updates the status of an order
     * @param orderId The order ID
     * @param newStatus The new order status
     * @return The updated order
     * @throws IllegalArgumentException if order not found or invalid status transition
     */
    Order updateOrderStatus(String orderId, Order.OrderStatus newStatus);

    /**
     * Cancels an order (if allowed by business rules)
     * @param orderId The order ID to cancel
     * @return The cancelled order
     * @throws IllegalArgumentException if order cannot be cancelled
     */
    Order cancelOrder(String orderId);

    // ===== ORDER QUERIES =====

    /**
     * Gets all orders
     * @return List of all orders
     */
    List<Order> getAllOrders();

    /**
     * Gets orders by status
     * @param status The order status to filter by
     * @return List of orders with the specified status
     */
    List<Order> getOrdersByStatus(Order.OrderStatus status);

    /**
     * Gets orders within a date range
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return List of orders within the date range
     */
    List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    // ===== STATISTICS =====

    /**
     * Gets the total revenue from all completed orders
     * @return Total revenue amount
     */
    double getTotalRevenue();

    /**
     * Gets the total amount spent by a user
     * @param userId The user ID
     * @return Total amount spent by the user
     */
    double getUserTotalSpent(String userId);

    /**
     * Gets the number of orders for a user
     * @param userId The user ID
     * @return Number of orders placed by the user
     */
    int getUserOrderCount(String userId);

    // ===== UTILITY OPERATIONS =====

    /**
     * Checks if an order exists
     * @param orderId The order ID to check
     * @return true if order exists, false otherwise
     */
    boolean orderExists(String orderId);

    /**
     * Gets the total number of orders
     * @return Total order count
     */
    int getOrderCount();

    /**
     * Clears all orders
     */
    void clearAll();
}