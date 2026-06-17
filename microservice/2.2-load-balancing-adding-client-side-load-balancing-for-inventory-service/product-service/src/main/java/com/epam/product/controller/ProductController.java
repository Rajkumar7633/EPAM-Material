package com.epam.product.controller;

import com.epam.product.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Value("${server.port}")
    private int serverPort;

    private static final List<Product> PRODUCTS = List.of(
            new Product(1L, "Laptop",      "High-performance laptop",          999.99),
            new Product(2L, "Mouse",       "Wireless optical mouse",            29.99),
            new Product(3L, "Keyboard",    "Mechanical keyboard",               79.99),
            new Product(4L, "Monitor",     "27-inch 4K monitor",               499.99),
            new Product(5L, "Headphones",  "Noise-cancelling headphones",      199.99)
    );

    @GetMapping
    public List<Product> getAllProducts() {
        logger.info("GET /products — served by product-service instance on port {}", serverPort);
        return PRODUCTS;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        logger.info("GET /products/{} — served by product-service instance on port {}", id, serverPort);
        return PRODUCTS.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
