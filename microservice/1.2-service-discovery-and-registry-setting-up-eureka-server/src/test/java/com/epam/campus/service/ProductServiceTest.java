package com.epam.campus.service;

import com.epam.campus.model.Product;
import com.epam.campus.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(new ProductRepository());
    }

    @Test
    void addProduct_assignsIdAndReturnsProduct() {
        Product product = new Product(null, "Laptop", "High-end laptop", 1299.99);

        Product saved = productService.addProduct(product);

        assertNotNull(saved.getId());
        assertEquals("Laptop", saved.getName());
        assertEquals("High-end laptop", saved.getDescription());
        assertEquals(1299.99, saved.getPrice());
    }

    @Test
    void getAllProducts_returnsAllAddedProducts() {
        productService.addProduct(new Product(null, "Phone", "Smartphone", 799.99));
        productService.addProduct(new Product(null, "Tablet", "Android tablet", 499.99));

        List<Product> products = productService.getAllProducts();

        assertEquals(2, products.size());
    }

    @Test
    void getProductById_returnsCorrectProduct() {
        Product saved = productService.addProduct(new Product(null, "Headphones", "Wireless headphones", 199.99));

        Optional<Product> found = productService.getProductById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Headphones", found.get().getName());
    }

    @Test
    void getProductById_returnsEmptyWhenNotFound() {
        Optional<Product> found = productService.getProductById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    void getAllProducts_returnsEmptyListWhenNoProducts() {
        List<Product> products = productService.getAllProducts();

        assertNotNull(products);
        assertTrue(products.isEmpty());
    }

    @Test
    void addProduct_ignoresClientSuppliedId_preventsCollisions() {
        // Even if a client supplies an ID, the service discards it and auto-generates
        Product product = new Product(999L, "Camera", "DSLR", 599.99);

        Product saved = productService.addProduct(product);

        assertNotNull(saved.getId());
        assertNotEquals(999L, saved.getId()); // supplied ID must be discarded
    }

    @Test
    void addProduct_eachProductGetsUniqueId() {
        Product first = productService.addProduct(new Product(null, "Monitor", "4K monitor", 399.99));
        Product second = productService.addProduct(new Product(null, "Keyboard", "Mechanical", 149.99));

        assertNotEquals(first.getId(), second.getId());
    }
}
