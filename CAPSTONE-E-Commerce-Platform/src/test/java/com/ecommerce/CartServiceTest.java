package com.ecommerce;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Product;
import com.ecommerce.service.CartService;
import com.ecommerce.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

/**
 * Unit tests for CartService
 */
public class CartServiceTest {

    private CartService cartService;
    private ProductService productService;
    private Product laptop;
    private Product phone;

    @BeforeEach
    public void setUp() {
        productService = new ProductService();
        cartService = new CartService(productService);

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
    public void testAddItemToCart() {
        cartService.addItemToCart("USER-001", "PROD-001", 2);

        Optional<Cart> cart = cartService.getCart("USER-001");
        assertTrue(cart.isPresent());
        assertEquals(1, cart.get().getProductCount());
        assertEquals(2, cart.get().getTotalItemCount());
        assertEquals(1299.99 * 2, cart.get().getTotalPrice(), 1e-6);
    }

    @Test
    public void testAddItemToCartValidation() {
        // Test non-existent product
        assertThrows(IllegalArgumentException.class, () -> {
            cartService.addItemToCart("USER-001", "NON-EXISTENT", 1);
        });

        // Test insufficient stock
        assertThrows(IllegalArgumentException.class, () -> {
            cartService.addItemToCart("USER-001", "PROD-002", 10); // only 5 in stock
        });

        // Test zero quantity
        assertThrows(IllegalArgumentException.class, () -> {
            cartService.addItemToCart("USER-001", "PROD-001", 0);
        });
    }

    @Test
    public void testAddMultipleItemsToCart() {
        cartService.addItemToCart("USER-001", "PROD-001", 1);
        cartService.addItemToCart("USER-001", "PROD-002", 2);

        Optional<Cart> cart = cartService.getCart("USER-001");
        assertTrue(cart.isPresent());
        assertEquals(2, cart.get().getProductCount());
        assertEquals(3, cart.get().getTotalItemCount());
        assertEquals(1299.99 + 799.99 * 2, cart.get().getTotalPrice(), 1e-6);
    }

    @Test
    public void testUpdateItemQuantity() {
        cartService.addItemToCart("USER-001", "PROD-001", 2);

        // Update quantity
        assertTrue(cartService.updateItemQuantity("USER-001", "PROD-001", 3));
        Optional<Cart> cart = cartService.getCart("USER-001");
        assertEquals(3, cart.get().getTotalItemCount());

        // Set to zero (remove item)
        assertTrue(cartService.updateItemQuantity("USER-001", "PROD-001", 0));
        assertTrue(cart.get().isEmpty());
    }

    @Test
    public void testRemoveItemFromCart() {
        cartService.addItemToCart("USER-001", "PROD-001", 2);
        cartService.addItemToCart("USER-001", "PROD-002", 1);

        assertTrue(cartService.removeItemFromCart("USER-001", "PROD-001"));
        Optional<Cart> cart = cartService.getCart("USER-001");
        assertEquals(1, cart.get().getProductCount());
        assertEquals(phone, cart.get().getItems().get(0).getProduct());
    }

    @Test
    public void testClearCart() {
        cartService.addItemToCart("USER-001", "PROD-001", 2);
        cartService.addItemToCart("USER-001", "PROD-002", 1);

        cartService.clearCart("USER-001");
        assertTrue(cartService.isCartEmpty("USER-001"));
        assertEquals(0.0, cartService.getCartTotal("USER-001"));
    }

    @Test
    public void testGetCartTotal() {
        cartService.addItemToCart("USER-001", "PROD-001", 2); // 2599.98
        cartService.addItemToCart("USER-001", "PROD-002", 1); // 799.99

        assertEquals(2599.98 + 799.99, cartService.getCartTotal("USER-001"), 1e-6);
        assertEquals(0.0, cartService.getCartTotal("NON-EXISTENT"));
    }

    @Test
    public void testGetCartItemCount() {
        cartService.addItemToCart("USER-001", "PROD-001", 2);
        cartService.addItemToCart("USER-001", "PROD-002", 3);

        assertEquals(5, cartService.getCartItemCount("USER-001"));
        assertEquals(0, cartService.getCartItemCount("NON-EXISTENT"));
    }

    @Test
    public void testIsCartEmpty() {
        assertTrue(cartService.isCartEmpty("USER-001"));

        cartService.addItemToCart("USER-001", "PROD-001", 1);
        assertFalse(cartService.isCartEmpty("USER-001"));

        cartService.clearCart("USER-001");
        assertTrue(cartService.isCartEmpty("USER-001"));
    }

    @Test
    public void testGetOrCreateCart() {
        Cart cart1 = cartService.getOrCreateCart("USER-001");
        assertEquals("USER-001", cart1.getUserId());

        Cart cart2 = cartService.getOrCreateCart("USER-001");
        assertSame(cart1, cart2); // Should return same instance
    }
}
