package com.myapp.service;

import com.myapp.model.Order;
import com.myapp.repository.OrderRepository;

import java.util.List;

public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order createOrder(Long userId, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Order order = new Order(null, userId, productId, quantity, "CREATED");
        return orderRepository.save(order);
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }

    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    /** Sums the price list attached to the order (no repository call needed). */
    public double calculateTotal(Order order) {
        if (order.getPrices() == null) {
            return 0.0;
        }
        return order.getPrices().stream()
                .mapToDouble(Double::doubleValue)
                .sum();
    }
}

