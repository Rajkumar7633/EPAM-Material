package com.ecommerce.service;

import com.ecommerce.model.Product;
import com.ecommerce.strategy.SearchStrategy;

import java.util.List;
import java.util.Optional;

/**
 * SERVICE INTERFACE: Product Service Contract
 *
 * SOLID PRINCIPLES DEMONSTRATION:
 * - DEPENDENCY INVERSION: High-level modules depend on abstractions, not concretions
 * - INTERFACE SEGREGATION: Focused interface with product-specific operations only
 *
 * DESIGN PATTERNS:
 * - INTERFACE PATTERN: Defines contract for product management operations
 * - STRATEGY PATTERN: Accepts SearchStrategy for pluggable search algorithms
 *
 * This interface enables:
 * - Multiple implementations (in-memory, database, remote service)
 * - Better testability through dependency injection
 * - Loose coupling between service consumers and implementations
 */
public interface IProductService {

    // ===== CRUD OPERATIONS =====

    /**
     * Adds a new product to the catalog
     * @param product The product to add
     * @throws IllegalArgumentException if product is null or invalid
     */
    void addProduct(Product product);

    /**
     * Updates an existing product
     * @param productId The ID of the product to update
     * @param updatedProduct The updated product data
     * @return The updated product
     * @throws IllegalArgumentException if parameters are invalid
     */
    Product updateProduct(String productId, Product updatedProduct);

    /**
     * Deletes a product from the catalog
     * @param productId The ID of the product to delete
     * @return true if product was deleted, false if not found
     */
    boolean deleteProduct(String productId);

    /**
     * Retrieves a product by its ID
     * @param productId The product ID
     * @return Optional containing the product if found
     */
    Optional<Product> getProductById(String productId);

    /**
     * Retrieves all products in the catalog
     * @return List of all products
     */
    List<Product> getAllProducts();

    // ===== SEARCH OPERATIONS =====

    /**
     * Searches products using a strategy pattern
     * @param strategy The search strategy to use
     * @return List of products matching the search criteria
     */
    List<Product> searchProducts(SearchStrategy strategy);

    /**
     * Searches products by name (case-insensitive)
     * @param name The name to search for
     * @return List of products with matching names
     */
    List<Product> searchByName(String name);

    /**
     * Searches products by category
     * @param category The category to search for
     * @return List of products in the specified category
     */
    List<Product> searchByCategory(String category);

    /**
     * Searches products within a price range
     * @param minPrice Minimum price (inclusive)
     * @param maxPrice Maximum price (inclusive)
     * @return List of products within the price range
     */
    List<Product> searchByPriceRange(double minPrice, double maxPrice);

    // ===== UTILITY OPERATIONS =====

    /**
     * Gets products with low stock levels
     * @param threshold The stock threshold
     * @return List of products with stock below threshold
     */
    List<Product> getLowStockProducts(int threshold);

    /**
     * Gets all products sorted by price
     * @param ascending true for ascending order, false for descending
     * @return List of products sorted by price
     */
    List<Product> getProductsSortedByPrice(boolean ascending);

    /**
     * Checks if a product exists
     * @param productId The product ID to check
     * @return true if product exists, false otherwise
     */
    boolean productExists(String productId);

    /**
     * Gets the total number of products
     * @return Total product count
     */
    int getProductCount();

    /**
     * Clears all products from the catalog
     */
    void clearAll();
}