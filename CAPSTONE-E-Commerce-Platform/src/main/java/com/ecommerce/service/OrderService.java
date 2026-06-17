package com.ecommerce.service;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Order;
import com.ecommerce.model.Product;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SERVICE LAYER: Order Service Implementation
 *
 * SOLID PRINCIPLES DEMONSTRATION:
 * - SINGLE RESPONSIBILITY: Handles only order-related business logic
 * - DEPENDENCY INVERSION: Depends on abstractions (IProductService, ICartService, IOrderService)
 * - OPEN/CLOSED: New order operations can be added without modification
 * - INTERFACE SEGREGATION: Implements focused IOrderService interface
 *
 * DESIGN PATTERNS:
 * - Repository Pattern: In-memory order storage
 * - Service Layer Pattern: Complex business logic encapsulation
 * - Dependency Injection: Multiple service dependencies
 *
 * BUSINESS RULES ENFORCED:
 * - Stock validation before order placement
 * - Atomic order operations (all or nothing)
 * - Order state management and transitions
 * - Revenue calculation and analytics
 * - Order history tracking per user
 */
public class OrderService implements IOrderService {
    private final Map<String, Order> orders;
    private final Map<String, List<Order>> userOrders;
    private final IProductService productService;
    private final ICartService cartService;
    private int orderCounter;

    /**
     * Constructor with dependency injection
     * @param productService Product service for stock management
     * @param cartService Cart service for cart operations
     */
    public OrderService(IProductService productService, ICartService cartService) {
        if (productService == null) {
            throw new IllegalArgumentException("ProductService cannot be null");
        }
        if (cartService == null) {
            throw new IllegalArgumentException("CartService cannot be null");
        }
        this.orders = new HashMap<>();
        this.userOrders = new HashMap<>();
        this.productService = productService;
        this.cartService = cartService;
        this.orderCounter = 1;
    }

    /**
     * Places an order from user's cart
     * @param userId User ID
     * @return Created order
     * @throws IllegalArgumentException if cart is empty
     * @throws InsufficientStockException if insufficient stock for any item
     */
    public Order placeOrder(String userId) throws InsufficientStockException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        
        Optional<Cart> cartOpt = cartService.getCart(userId);
        if (cartOpt.isEmpty() || cartOpt.get().isEmpty()) {
            throw new IllegalArgumentException("Cannot place order with empty cart");
        }
        
        Cart cart = cartOpt.get();
        List<CartItem> items = cart.getItems();
        
        // Validate stock availability
        for (CartItem item : items) {
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException(
                    "Insufficient stock for product: " + product.getName() +
                    " (available: " + product.getStock() + ", requested: " + item.getQuantity() + ")");
            }
        }
        
        // Create order
        String orderId = generateOrderId();
        Order order = new Order.Builder(orderId, userId)
                .items(new ArrayList<>(items))
                .totalAmount(cart.getTotalPrice())
                .orderDate(LocalDateTime.now())
                .status(Order.OrderStatus.PENDING)
                .build();
        
        // Reduce product stock
        for (CartItem item : items) {
            item.getProduct().reduceStock(item.getQuantity());
        }
        
        // Save order
        orders.put(orderId, order);
        userOrders.computeIfAbsent(userId, k -> new ArrayList<>()).add(order);
        
        // Clear cart after successful order
        cartService.clearCart(userId);
        
        return order;
    }

    /**
     * Retrieves order by ID using Optional
     * @param orderId Order ID
     * @return Optional containing order if found
     */
    public Optional<Order> getOrderById(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(orders.get(orderId));
    }

    /**
     * Retrieves all orders for a user
     * @param userId User ID
     * @return List of user's orders, sorted by date (newest first)
     */
    public List<Order> getUserOrderHistory(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        return userOrders.getOrDefault(userId, Collections.emptyList())
                .stream()
                .sorted(Comparator.comparing(Order::getOrderDate).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Updates order status
     * @param orderId Order ID
     * @param newStatus New status
     * @return Updated order
     * @throws IllegalArgumentException if order not found
     */
    public Order updateOrderStatus(String orderId, Order.OrderStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Order status cannot be null");
        }
        
        Order order = getOrderById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        
        order.setStatus(newStatus);
        return order;
    }

    /**
     * Cancels an order and restores product stock
     * @param orderId Order ID to cancel
     * @return Cancelled order
     * @throws IllegalArgumentException if order not found or already shipped/delivered
     */
    public Order cancelOrder(String orderId) {
        Order order = getOrderById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        
        if (order.getStatus() == Order.OrderStatus.SHIPPED || 
            order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Cannot cancel order that has been shipped or delivered");
        }
        
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Order is already cancelled");
        }
        
        // Restore product stock
        order.getItems().forEach(item -> {
            Product product = item.getProduct();
            productService.getProductById(product.getId()).ifPresent(p -> {
                p.addStock(item.getQuantity());
            });
        });
        
        order.setStatus(Order.OrderStatus.CANCELLED);
        return order;
    }

    /**
     * Gets all orders
     * @return Unmodifiable list of all orders
     */
    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(new ArrayList<>(orders.values()));
    }

    /**
     * Gets orders by status using Stream API
     * @param status Order status to filter by
     * @return List of orders with specified status
     */
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        if (status == null) {
            return Collections.emptyList();
        }
        
        return orders.values().stream()
                .filter(order -> order.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Gets orders within date range using Stream API
     * @param startDate Start date
     * @param endDate End date
     * @return List of orders within date range
     */
    public List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        return orders.values().stream()
                .filter(order -> !order.getOrderDate().isBefore(startDate) && 
                               !order.getOrderDate().isAfter(endDate))
                .collect(Collectors.toList());
    }

    /**
     * Calculates total revenue using Stream API and Lambda
     * @return Total revenue from all confirmed/shipped/delivered orders
     */
    public double getTotalRevenue() {
        return orders.values().stream()
                .filter(order -> order.getStatus() != Order.OrderStatus.CANCELLED &&
                               order.getStatus() != Order.OrderStatus.PENDING)
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }

    /**
     * Calculates total revenue for a specific user
     * @param userId User ID
     * @return Total amount spent by user
     */
    public double getUserTotalSpent(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return 0.0;
        }
        
        return userOrders.getOrDefault(userId, Collections.emptyList())
                .stream()
                .filter(order -> order.getStatus() != Order.OrderStatus.CANCELLED)
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }

    /**
     * Gets count of orders for a user
     * @param userId User ID
     * @return Number of orders
     */
    public int getUserOrderCount(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return 0;
        }
        return userOrders.getOrDefault(userId, Collections.emptyList()).size();
    }

    /**
     * Checks if order exists
     * @param orderId Order ID to check
     * @return true if order exists
     */
    public boolean orderExists(String orderId) {
        return orderId != null && orders.containsKey(orderId);
    }

    /**
     * Gets total count of orders
     * @return Total number of orders
     */
    public int getOrderCount() {
        return orders.size();
    }

    /**
     * Generates unique order ID
     * @return Generated order ID
     */
    private synchronized String generateOrderId() {
        return "ORD" + String.format("%06d", orderCounter++);
    }

    /**
     * Clears all orders (useful for testing)
     */
    public void clearAll() {
        orders.clear();
        userOrders.clear();
        orderCounter = 1;
    }
}
