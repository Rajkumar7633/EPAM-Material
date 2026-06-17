package com.ecommerce.factory;

import com.ecommerce.model.Product;

import java.util.UUID;

/**
 * FACTORY PATTERN: Product Factory Implementation
 *
 * DESIGN PATTERN: Factory Pattern (Static Factory Methods)
 * - Provides centralized product creation logic
 * - Encapsulates object creation complexity
 * - Offers multiple creation methods for different use cases
 * - Ensures consistent product creation across the application
 *
 * SOLID PRINCIPLES:
 * - SINGLE RESPONSIBILITY: Only responsible for product creation
 * - OPEN/CLOSED: New product creation methods can be added without modification
 *
 * CREATION METHODS PROVIDED:
 * - createProduct(): Basic product with auto-generated ID
 * - createElectronicsProduct(): Pre-categorized electronics product
 * - createClothingProduct(): Pre-categorized clothing product
 * - createBooksProduct(): Pre-categorized books product
 * - createProductWithId(): Product with specified ID
 *
 * BENEFITS:
 * - ID generation centralized and consistent
 * - Category standardization
 * - Builder pattern integration
 * - Validation encapsulation
 *
 * JAVA 8 FEATURES:
 * - Static methods for functional programming approach
 * - Method chaining with Builder pattern
 */
public class ProductFactory {

    /**
     * GENERIC PRODUCT CREATION: Creates product with auto-generated ID
     *
     * USE CASE: General product creation without category assumptions
     * ID GENERATION: UUID-based for uniqueness
     *
     * @param name Product name (required)
     * @param category Product category (required)
     * @param price Product price (validated by Builder)
     * @param stock Initial stock quantity (validated by Builder)
     * @return Fully constructed Product object
     */
    public static Product createProduct(String name, String category, double price, int stock) {
        return new Product.Builder(generateProductId())
                .name(name)
                .category(category)
                .price(price)
                .stock(stock)
                .build();
    }

    /**
     * Creates a product with auto-generated ID and description
     * @param name Product name
     * @param category Product category
     * @param price Product price
     * @param stock Initial stock
     * @param description Product description
     * @return Created product
     */
    public static Product createProduct(String name, String category, double price, 
                                       int stock, String description) {
        return new Product.Builder(generateProductId())
                .name(name)
                .category(category)
                .price(price)
                .stock(stock)
                .description(description)
                .build();
    }

    /**
     * Creates a product with specified ID
     * @param id Product ID
     * @param name Product name
     * @param category Product category
     * @param price Product price
     * @param stock Initial stock
     * @return Created product
     */
    public static Product createProductWithId(String id, String name, String category, 
                                             double price, int stock) {
        return new Product.Builder(id)
                .name(name)
                .category(category)
                .price(price)
                .stock(stock)
                .build();
    }

    /**
     * Creates an electronics product (predefined category)
     * @param name Product name
     * @param price Product price
     * @param stock Initial stock
     * @return Created electronics product
     */
    public static Product createElectronicsProduct(String name, double price, int stock) {
        return createProduct(name, "Electronics", price, stock);
    }

    /**
     * Creates a clothing product (predefined category)
     * @param name Product name
     * @param price Product price
     * @param stock Initial stock
     * @return Created clothing product
     */
    public static Product createClothingProduct(String name, double price, int stock) {
        return createProduct(name, "Clothing", price, stock);
    }

    /**
     * Creates a books product (predefined category)
     * @param name Product name
     * @param price Product price
     * @param stock Initial stock
     * @return Created books product
     */
    public static Product createBooksProduct(String name, double price, int stock) {
        return createProduct(name, "Books", price, stock);
    }

    /**
     * Creates a home & kitchen product (predefined category)
     * @param name Product name
     * @param price Product price
     * @param stock Initial stock
     * @return Created home & kitchen product
     */
    public static Product createHomeKitchenProduct(String name, double price, int stock) {
        return createProduct(name, "Home & Kitchen", price, stock);
    }

    /**
     * Generates a unique product ID
     * @return Generated product ID
     */
    private static String generateProductId() {
        return "PROD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}