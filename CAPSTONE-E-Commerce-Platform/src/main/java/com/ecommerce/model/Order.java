package com.ecommerce.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents an order placed by a user in the e-commerce platform.
 *
 * DESIGN PATTERN: Builder Pattern (Internal Builder)
 * - Complex order construction with multiple items
 * - Immutable order data after creation
 * - Order integrity maintained through immutability
 *
 * OOP PRINCIPLES:
 * - Encapsulation: Private fields with controlled access
 * - Immutability: Most fields are final (order integrity)
 * - Data Integrity: Order state cannot be corrupted
 *
 * BUSINESS RULES:
 * - Order ID is unique and immutable
 * - User association is immutable
 * - Items list is immutable (defensive copying)
 * - Total amount calculated from items
 * - Status can change (order lifecycle)
 * - Timestamp represents order creation time
 *
 * ORDER LIFECYCLE:
 * PENDING -> CONFIRMED -> SHIPPED -> DELIVERED
 * Alternative: PENDING -> CANCELLED
 *
 * JAVA 8 FEATURES:
 * - LocalDateTime: Modern date/time handling
 * - Stream API: Used in total calculations
 */
public class Order {
    // IMMUTABLE FIELDS: Order identity and core data cannot change
    private final String orderId;
    private final String userId;
    private final List<CartItem> items; // Defensive copy made immutable
    private final double totalAmount;
    private final LocalDateTime orderDate;

    // MUTABLE FIELD: Order status can change during lifecycle
    private OrderStatus status;

    /**
     * ORDER STATUS ENUM: Defines possible order states
     *
     * BUSINESS WORKFLOW:
     * - PENDING: Order placed, awaiting confirmation
     * - CONFIRMED: Order confirmed, being prepared
     * - SHIPPED: Order shipped to customer
     * - DELIVERED: Order received by customer
     * - CANCELLED: Order cancelled (can happen at any pending state)
     */
    public enum OrderStatus {
        PENDING,
        CONFIRMED,
        SHIPPED,
        DELIVERED,
        CANCELLED
    }

    /**
     * Private constructor for Builder pattern
     */
    private Order(Builder builder) {
        this.orderId = builder.orderId;
        this.userId = builder.userId;
        this.items = new ArrayList<>(builder.items);
        this.totalAmount = builder.totalAmount;
        this.orderDate = builder.orderDate;
        this.status = builder.status;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getUserId() {
        return userId;
    }

    /**
     * Returns unmodifiable view of order items
     */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Updates order status
     * @param status New status
     */
    public void setStatus(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Order status cannot be null");
        }
        this.status = status;
    }

    /**
     * Calculates total number of items in order
     */
    public int getTotalItemCount() {
        return items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Order{")
                .append("orderId='").append(orderId).append('\'')
                .append(", userId='").append(userId).append('\'')
                .append(", totalAmount=").append(totalAmount)
                .append(", orderDate=").append(orderDate)
                .append(", status=").append(status)
                .append(", items=[\n");
        
        items.forEach(item -> sb.append("  ").append(item).append("\n"));
        sb.append("]}");
        
        return sb.toString();
    }

    /**
     * Builder class for Order (Builder Pattern)
     */
    public static class Builder {
        private final String orderId;
        private final String userId;
        private List<CartItem> items = new ArrayList<>();
        private double totalAmount;
        private LocalDateTime orderDate = LocalDateTime.now();
        private OrderStatus status = OrderStatus.PENDING;

        public Builder(String orderId, String userId) {
            if (orderId == null || orderId.trim().isEmpty()) {
                throw new IllegalArgumentException("Order ID cannot be null or empty");
            }
            if (userId == null || userId.trim().isEmpty()) {
                throw new IllegalArgumentException("User ID cannot be null or empty");
            }
            this.orderId = orderId;
            this.userId = userId;
        }

        public Builder items(List<CartItem> items) {
            if (items == null || items.isEmpty()) {
                throw new IllegalArgumentException("Order must contain at least one item");
            }
            this.items = new ArrayList<>(items);
            return this;
        }

        public Builder totalAmount(double totalAmount) {
            if (totalAmount < 0) {
                throw new IllegalArgumentException("Total amount cannot be negative");
            }
            this.totalAmount = totalAmount;
            return this;
        }

        public Builder orderDate(LocalDateTime orderDate) {
            if (orderDate == null) {
                throw new IllegalArgumentException("Order date cannot be null");
            }
            this.orderDate = orderDate;
            return this;
        }

        public Builder status(OrderStatus status) {
            if (status == null) {
                throw new IllegalArgumentException("Order status cannot be null");
            }
            this.status = status;
            return this;
        }

        /**
         * Builds and validates the Order
         */
        public Order build() {
            if (items == null || items.isEmpty()) {
                throw new IllegalArgumentException("Order must contain at least one item");
            }
            if (totalAmount < 0) {
                throw new IllegalArgumentException("Total amount cannot be negative");
            }
            return new Order(this);
        }
    }
}