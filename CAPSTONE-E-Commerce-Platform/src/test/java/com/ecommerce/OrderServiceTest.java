package com.ecommerce;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.model.*;
import com.ecommerce.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

/**
 * Unit tests for OrderService
 */
public class OrderServiceTest {

    private OrderService orderService;
    private ProductService productService;
    private CartService cartService;
    private Product laptop;
    private Product phone;

    @BeforeEach
    public void setUp() {
        productService = new ProductService();
        cartService = new CartService(productService);
        orderService = new OrderService(productService, cartService);

        laptop = new Product.Builder("PROD-001")
                .name("Gaming Laptop")
                .category("Electronics")
                .price(1299.99)
                .stock(10)
                .build();

        phone = new Product.Builder("PROD-002")
                .name("Smartphone")
                .category("Electronics")
                .price(799.99)
                .stock(5)
                .build();

        productService.addProduct(laptop);
        productService.addProduct(phone);
    }

    @Test
    public void testPlaceOrder() throws InsufficientStockException {
        // Add items to cart
        cartService.addItemToCart("USER-001", "PROD-001", 2);
        cartService.addItemToCart("USER-001", "PROD-002", 1);

        // Place order
        Order order = orderService.placeOrder("USER-001");

        assertNotNull(order);
        assertEquals("USER-001", order.getUserId());
        assertEquals(Order.OrderStatus.PENDING, order.getStatus());
        assertEquals(3, order.getTotalItemCount());
        assertEquals(1299.99 * 2 + 799.99, order.getTotalAmount(), 1e-6);

        // Check stock was reduced
        assertEquals(8, laptop.getStock());
        assertEquals(4, phone.getStock());

        // Check cart was cleared
        assertTrue(cartService.isCartEmpty("USER-001"));
    }

    @Test
    public void testPlaceOrderValidation() {
        // Test empty cart
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.placeOrder("USER-001");
        });

        // Test insufficient stock handled at add time by CartService
        assertThrows(IllegalArgumentException.class, () -> {
            cartService.addItemToCart("USER-001", "PROD-002", 10); // only 5 available
        });
    }

    @Test
    public void testGetOrderById() throws InsufficientStockException {
        cartService.addItemToCart("USER-001", "PROD-001", 1);
        Order order = orderService.placeOrder("USER-001");

        Optional<Order> found = orderService.getOrderById(order.getOrderId());
        assertTrue(found.isPresent());
        assertEquals(order, found.get());

        assertFalse(orderService.getOrderById("NON-EXISTENT").isPresent());
    }

    @Test
    public void testGetUserOrderHistory() throws InsufficientStockException {
        // Place multiple orders
        cartService.addItemToCart("USER-001", "PROD-001", 1);
        Order order1 = orderService.placeOrder("USER-001");

        cartService.addItemToCart("USER-001", "PROD-002", 1);
        Order order2 = orderService.placeOrder("USER-001");

        List<Order> history = orderService.getUserOrderHistory("USER-001");
        assertEquals(2, history.size());
        // Should be sorted by date descending (most recent first)
        assertEquals(order2.getOrderId(), history.get(0).getOrderId());
        assertEquals(order1.getOrderId(), history.get(1).getOrderId());
    }

    @Test
    public void testUpdateOrderStatus() throws InsufficientStockException {
        cartService.addItemToCart("USER-001", "PROD-001", 1);
        Order order = orderService.placeOrder("USER-001");

        Order updated = orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.CONFIRMED);
        assertNotNull(updated);
        assertEquals(Order.OrderStatus.CONFIRMED, updated.getStatus());

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.updateOrderStatus("NON-EXISTENT", Order.OrderStatus.SHIPPED);
        });
    }

    @Test
    public void testCancelOrder() throws InsufficientStockException {
        cartService.addItemToCart("USER-001", "PROD-001", 2);
        Order order = orderService.placeOrder("USER-001");

        // Cancel order
        Order cancelled = orderService.cancelOrder(order.getOrderId());
        assertEquals(Order.OrderStatus.CANCELLED, cancelled.getStatus());

        // Check stock was restored
        assertEquals(10, laptop.getStock()); // back to original

        // Cannot cancel non-existent order
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.cancelOrder("NON-EXISTENT");
        });
    }

    @Test
    public void testCannotCancelShippedOrder() throws InsufficientStockException {
        cartService.addItemToCart("USER-001", "PROD-001", 1);
        Order order = orderService.placeOrder("USER-001");

        orderService.updateOrderStatus(order.getOrderId(), Order.OrderStatus.SHIPPED);

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.cancelOrder(order.getOrderId());
        });
    }

    @Test
    public void testGetOrdersByStatus() throws InsufficientStockException {
        cartService.addItemToCart("USER-001", "PROD-001", 1);
        Order order1 = orderService.placeOrder("USER-001");

        cartService.addItemToCart("USER-002", "PROD-002", 1);
        Order order2 = orderService.placeOrder("USER-002");

        orderService.updateOrderStatus(order1.getOrderId(), Order.OrderStatus.CONFIRMED);

        List<Order> pendingOrders = orderService.getOrdersByStatus(Order.OrderStatus.PENDING);
        assertEquals(1, pendingOrders.size());
        assertEquals(order2.getOrderId(), pendingOrders.get(0).getOrderId());

        List<Order> confirmedOrders = orderService.getOrdersByStatus(Order.OrderStatus.CONFIRMED);
        assertEquals(1, confirmedOrders.size());
        assertEquals(order1.getOrderId(), confirmedOrders.get(0).getOrderId());
    }

    @Test
    public void testGetTotalRevenue() throws InsufficientStockException {
        cartService.addItemToCart("USER-001", "PROD-001", 1);
        Order order1 = orderService.placeOrder("USER-001");

        cartService.addItemToCart("USER-002", "PROD-002", 1);
        Order order2 = orderService.placeOrder("USER-002");

        // Only delivered orders count towards revenue
        orderService.updateOrderStatus(order1.getOrderId(), Order.OrderStatus.DELIVERED);

        double revenue = orderService.getTotalRevenue();
        assertEquals(1299.99, revenue);
    }

    @Test
    public void testOrderExists() throws InsufficientStockException {
        cartService.addItemToCart("USER-001", "PROD-001", 1);
        Order order = orderService.placeOrder("USER-001");

        assertTrue(orderService.orderExists(order.getOrderId()));
        assertFalse(orderService.orderExists("NON-EXISTENT"));
    }
}
