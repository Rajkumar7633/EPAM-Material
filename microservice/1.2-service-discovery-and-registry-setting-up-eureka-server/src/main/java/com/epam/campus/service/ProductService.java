package com.epam.campus.service;

import com.epam.campus.model.Product;
import com.epam.campus.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Business logic layer for the ProductService microservice.
 * Delegates persistence to {@link ProductRepository} and enforces
 * domain rules such as always auto-generating product IDs on creation.
 */
@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Creates a new product. Any client-supplied ID is discarded to prevent
     * duplicate-ID collisions; the repository always assigns the ID.
     *
     * @param product the product details to persist
     * @return the saved product with its auto-generated ID
     */
    public Product addProduct(Product product) {
        product.setId(null); // always auto-generate; prevents duplicate-ID collisions
        Product saved = productRepository.save(product);
        logger.info("Product created with id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    /**
     * Returns all products in the store.
     *
     * @return list of all products; never {@code null}
     */
    public List<Product> getAllProducts() {
        List<Product> products = productRepository.findAll();
        logger.info("Fetched {} product(s)", products.size());
        return products;
    }

    /**
     * Retrieves a product by its unique ID.
     *
     * @param id the product ID to look up
     * @return an {@link Optional} containing the product, or empty if not found
     */
    public Optional<Product> getProductById(Long id) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isPresent()) {
            logger.info("Product found with id={}", id);
        } else {
            logger.warn("Product not found with id={}", id);
        }
        return product;
    }
}
