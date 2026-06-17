package com.ecommerce;

import com.ecommerce.model.Product;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Product model
 */
public class ProductTest {

    @Test
    public void testProductBuilder() {
        Product product = new Product.Builder("PROD-001")
                .name("Test Product")
                .category("Test Category")
                .price(99.99)
                .stock(10)
                .description("Test description")
                .build();

        assertEquals("PROD-001", product.getId());
        assertEquals("Test Product", product.getName());
        assertEquals("Test Category", product.getCategory());
        assertEquals(99.99, product.getPrice());
        assertEquals(10, product.getStock());
        assertEquals("Test description", product.getDescription());
    }

    @Test
    public void testProductBuilderValidation() {
        // Test null ID
        assertThrows(IllegalArgumentException.class, () -> {
            new Product.Builder(null);
        });

        // Test empty ID
        assertThrows(IllegalArgumentException.class, () -> {
            new Product.Builder("");
        });

        // Test build without required fields
        assertThrows(IllegalArgumentException.class, () -> {
            new Product.Builder("PROD-001").build();
        });
    }

    @Test
    public void testSettersValidation() {
        Product product = new Product.Builder("PROD-001")
                .name("Test")
                .category("Test")
                .price(10.0)
                .stock(1)
                .build();

        // Test negative price
        assertThrows(IllegalArgumentException.class, () -> {
            product.setPrice(-1.0);
        });

        // Test negative stock
        assertThrows(IllegalArgumentException.class, () -> {
            product.setStock(-1);
        });
    }

    @Test
    public void testStockOperations() {
        Product product = new Product.Builder("PROD-001")
                .name("Test")
                .category("Test")
                .price(10.0)
                .stock(10)
                .build();

        // Test reduce stock
        product.reduceStock(3);
        assertEquals(7, product.getStock());

        // Test add stock
        product.addStock(5);
        assertEquals(12, product.getStock());

        // Test reduce more than available
        assertThrows(IllegalArgumentException.class, () -> {
            product.reduceStock(20);
        });
    }

    @Test
    public void testEqualsAndHashCode() {
        Product product1 = new Product.Builder("PROD-001")
                .name("Test")
                .category("Test")
                .price(10.0)
                .stock(1)
                .build();

        Product product2 = new Product.Builder("PROD-001")
                .name("Different Name")
                .category("Different Category")
                .price(20.0)
                .stock(5)
                .build();

        Product product3 = new Product.Builder("PROD-002")
                .name("Test")
                .category("Test")
                .price(10.0)
                .stock(1)
                .build();

        assertEquals(product1, product2); // Same ID
        assertNotEquals(product1, product3); // Different ID
        assertEquals(product1.hashCode(), product2.hashCode());
    }
}
