package com.epam.campus.controller;

import com.epam.campus.model.Product;
import com.epam.campus.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing CRUD endpoints for the ProductService microservice.
 *
 * <ul>
 *   <li>POST  /products       — create a new product</li>
 *   <li>GET   /products       — retrieve all products</li>
 *   <li>GET   /products/{id}  — retrieve a product by ID</li>
 * </ul>
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Creates a new product from the validated request body.
     *
     * @param product the product data to create (name and positive price required)
     * @return {@code 201 Created} with the saved product, or {@code 400 Bad Request} on validation failure
     */
    @PostMapping
    public ResponseEntity<Product> addProduct(@Valid @RequestBody Product product) {
        logger.info("Request to create product: name={}", product.getName());
        Product saved = productService.addProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Returns all products currently stored in the service.
     *
     * @return {@code 200 OK} with a (possibly empty) list of products
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        logger.info("Request to fetch all products");
        return ResponseEntity.ok(productService.getAllProducts());
    }

    /**
     * Returns the product with the given ID.
     *
     * @param id the product ID path variable
     * @return {@code 200 OK} with the product, or {@code 404 Not Found} if absent
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        logger.info("Request to fetch product with id={}", id);
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
