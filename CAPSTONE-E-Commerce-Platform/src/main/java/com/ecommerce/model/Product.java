
package com.ecommerce.model;

import java.util.Objects;

/**
 * Represents a product in the e-commerce platform.
 * Uses Builder pattern for flexible object construction.
 */
public class Product {
    // FINAL FIELD: Ensures product ID immutability (identity cannot change)
    private final String id;

    // MUTABLE FIELDS: Can be updated after construction
    private String name;
    private String category;
    private double price;
    private int stock;
    private String description;

    /**
     * PRIVATE CONSTRUCTOR: Enforces Builder pattern usage
     * @param builder The Builder instance containing validated data
     */
    private Product(Builder builder) {
        // ASSIGNMENT: Direct assignment from validated builder data
        this.id = builder.id;
        this.name = builder.name;
        this.category = builder.category;
        this.price = builder.price;
        this.stock = builder.stock;
        this.description = builder.description;
    }

    // ===== GETTERS =====
    // Provide controlled read access to private fields
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public String getDescription() {
        return description;
    }

    // ===== SETTERS WITH VALIDATION =====
    // Encapsulation with data validation - ensures data integrity

    /**
     * Sets the product name.
     * @param name The product name
     * @throws IllegalArgumentException if name is null or empty
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        this.name = name;
    }

    /**
     * Sets the product category.
     * @param category The product category
     * @throws IllegalArgumentException if category is null or empty
     */
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be null or empty");
        }
        this.category = category;
    }

    /**
     * Sets the product price.
     * @param price The product price
     * @throws IllegalArgumentException if price is negative
     */
    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Product price cannot be negative");
        }
        this.price = price;
    }

    /**
     * Sets the product stock.
     * @param stock The product stock quantity
     * @throws IllegalArgumentException if stock is negative
     */
    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Product stock cannot be negative");
        }
        this.stock = stock;
    }

    /**
     * Sets the product description.
     * @param description The product description (can be null)
     */
    public void setDescription(String description) {
        this.description = description;
    }

    // ===== BUSINESS LOGIC METHODS =====
    // Core product operations with business rule validation

    /**
     * Reduces product stock.
     * @param quantity Amount to reduce from stock
     * @throws IllegalArgumentException if quantity exceeds available stock
     */
    public void reduceStock(int quantity) {
        if (quantity > this.stock) {
            throw new IllegalArgumentException("Insufficient stock available");
        }
        this.stock -= quantity;
    }

    /**
     * Increases product stock.
     * @param quantity Amount to add to stock
     * @throws IllegalArgumentException if quantity is negative
     */
    public void addStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity to add cannot be negative");
        }
        this.stock += quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", description='" + description + '\'' +
                '}';
    }

    /**
     * Builder pattern implementation for Product construction.
     */
    public static class Builder {
        // REQUIRED FIELD: Must be provided in constructor
        private final String id;

        // OPTIONAL FIELDS: Can be set via builder methods
        private String name;
        private String category;
        private double price;
        private int stock;
        private String description;

        /**
         * Builder constructor.
         * @param id The unique product identifier
         * @throws IllegalArgumentException if id is null or empty
         */
        public Builder(String id) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Product ID cannot be null or empty");
            }
            this.id = id;
        }

        // ===== FLUENT BUILDER METHODS =====
        // Each method returns 'this' for method chaining

        /**
         * Sets the product name.
         * @param name Product name
         * @return Builder instance for chaining
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the product category.
         * @param category Product category
         * @return Builder instance for chaining
         */
        public Builder category(String category) {
            this.category = category;
            return this;
        }

        /**
         * Sets the product price.
         * @param price Product price
         * @return Builder instance for chaining
         */
        public Builder price(double price) {
            this.price = price;
            return this;
        }

        /**
         * Sets the initial stock quantity.
         * @param stock Initial stock amount
         * @return Builder instance for chaining
         */
        public Builder stock(int stock) {
            this.stock = stock;
            return this;
        }

        /**
         * Sets the product description.
         * @param description Product description
         * @return Builder instance for chaining
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Builds the Product object with validation.
         * @return Fully constructed Product object
         * @throws IllegalArgumentException if validation fails
         */
        public Product build() {
            // VALIDATION: Ensure all required fields are properly set
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Product name is required");
            }
            if (category == null || category.trim().isEmpty()) {
                throw new IllegalArgumentException("Product category is required");
            }
            if (price < 0) {
                throw new IllegalArgumentException("Product price cannot be negative");
            }
            if (stock < 0) {
                throw new IllegalArgumentException("Product stock cannot be negative");
            }

            // CONSTRUCTION: Create validated Product instance
            return new Product(this);
        }
    }
}