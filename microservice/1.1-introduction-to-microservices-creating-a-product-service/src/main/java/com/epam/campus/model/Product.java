package com.epam.campus.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * Represents a product in the ProductService microservice.
 * Contains the product's identity, name, optional description, and price.
 */
public class Product {

    private Long id;

    /** Product name — must not be blank. */
    @NotBlank(message = "Product name must not be blank")
    private String name;

    private String description;

    /** Product price — must be a positive value. */
    @Positive(message = "Price must be greater than zero")
    private double price;

    public Product() {
    }

    public Product(Long id, String name, String description, double price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
    }

    /**
     * Returns the unique identifier of this product.
     *
     * @return product ID, or {@code null} if not yet persisted
     */
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the name of this product.
     *
     * @return product name
     */
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the description of this product.
     *
     * @return product description, may be {@code null}
     */
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the price of this product.
     *
     * @return product price (must be positive)
     */
    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
