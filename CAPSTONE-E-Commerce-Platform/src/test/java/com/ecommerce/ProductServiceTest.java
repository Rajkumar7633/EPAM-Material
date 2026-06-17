package com.ecommerce;

import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;
import com.ecommerce.strategy.NameSearchStrategy;
import com.ecommerce.strategy.CategorySearchStrategy;
import com.ecommerce.strategy.PriceRangeSearchStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

/**
 * Unit tests for ProductService
 */
public class ProductServiceTest {

    private ProductService productService;
    private Product laptop;
    private Product phone;
    private Product shirt;

    @BeforeEach
    public void setUp() {
        productService = new ProductService();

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
                .stock(25)
                .build();

        shirt = new Product.Builder("PROD-003")
                .name("Cotton T-Shirt")
                .category("Clothing")
                .price(29.99)
                .stock(50)
                .build();
    }

    @Test
    public void testAddProduct() {
        productService.addProduct(laptop);
        assertEquals(1, productService.getProductCount());
        assertTrue(productService.productExists("PROD-001"));
    }

    @Test
    public void testAddProductValidation() {
        // Test null product
        assertThrows(IllegalArgumentException.class, () -> {
            productService.addProduct(null);
        });

        // Test duplicate ID
        productService.addProduct(laptop);
        assertThrows(IllegalArgumentException.class, () -> {
            productService.addProduct(laptop);
        });
    }

    @Test
    public void testGetProductById() {
        productService.addProduct(laptop);
        Optional<Product> found = productService.getProductById("PROD-001");
        assertTrue(found.isPresent());
        assertEquals(laptop, found.get());

        // Test non-existent product
        assertFalse(productService.getProductById("NON-EXISTENT").isPresent());
    }

    @Test
    public void testUpdateProduct() {
        productService.addProduct(laptop);

        Product updated = new Product.Builder("PROD-001")
                .name("Updated Laptop")
                .category("Electronics")
                .price(1399.99)
                .stock(8)
                .build();

        Product result = productService.updateProduct("PROD-001", updated);
        assertEquals("Updated Laptop", result.getName());
        assertEquals(1399.99, result.getPrice());
    }

    @Test
    public void testDeleteProduct() {
        productService.addProduct(laptop);
        assertTrue(productService.deleteProduct("PROD-001"));
        assertFalse(productService.productExists("PROD-001"));
        assertFalse(productService.deleteProduct("NON-EXISTENT"));
    }

    @Test
    public void testSearchByName() {
        productService.addProduct(laptop);
        productService.addProduct(phone);
        productService.addProduct(shirt);

        List<Product> results = productService.searchByName("laptop");
        assertEquals(1, results.size());
        assertEquals(laptop, results.get(0));
    }

    @Test
    public void testSearchByCategory() {
        productService.addProduct(laptop);
        productService.addProduct(phone);
        productService.addProduct(shirt);

        List<Product> results = productService.searchByCategory("Electronics");
        assertEquals(2, results.size());
        assertTrue(results.contains(laptop));
        assertTrue(results.contains(phone));
    }

    @Test
    public void testSearchByPriceRange() {
        productService.addProduct(laptop);
        productService.addProduct(phone);
        productService.addProduct(shirt);

        List<Product> results = productService.searchByPriceRange(25.0, 100.0);
        assertEquals(1, results.size());
        assertEquals(shirt, results.get(0));
    }

    @Test
    public void testStrategyPattern() {
        productService.addProduct(laptop);
        productService.addProduct(phone);
        productService.addProduct(shirt);

        // Name search
        NameSearchStrategy nameStrategy = new NameSearchStrategy("Gaming");
        List<Product> nameResults = productService.searchProducts(nameStrategy);
        assertEquals(1, nameResults.size());

        // Category search
        CategorySearchStrategy categoryStrategy = new CategorySearchStrategy("Electronics");
        List<Product> categoryResults = productService.searchProducts(categoryStrategy);
        assertEquals(2, categoryResults.size());

        // Price range search
        PriceRangeSearchStrategy priceStrategy = new PriceRangeSearchStrategy(700, 1400);
        List<Product> priceResults = productService.searchProducts(priceStrategy);
        assertEquals(2, priceResults.size());
    }

    @Test
    public void testGetLowStockProducts() {
        Product lowStock = new Product.Builder("PROD-004")
                .name("Low Stock Item")
                .category("Test")
                .price(10.0)
                .stock(5)
                .build();

        productService.addProduct(laptop); // stock 10
        productService.addProduct(lowStock); // stock 5

        List<Product> lowStockProducts = productService.getLowStockProducts(8);
        assertEquals(1, lowStockProducts.size());
        assertEquals(lowStock, lowStockProducts.get(0));
    }

    @Test
    public void testGetProductsSortedByPrice() {
        productService.addProduct(shirt); // 29.99
        productService.addProduct(phone); // 799.99
        productService.addProduct(laptop); // 1299.99

        List<Product> ascending = productService.getProductsSortedByPrice(true);
        assertEquals(shirt, ascending.get(0));
        assertEquals(phone, ascending.get(1));
        assertEquals(laptop, ascending.get(2));

        List<Product> descending = productService.getProductsSortedByPrice(false);
        assertEquals(laptop, descending.get(0));
        assertEquals(phone, descending.get(1));
        assertEquals(shirt, descending.get(2));
    }
}
