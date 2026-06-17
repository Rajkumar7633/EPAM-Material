package com.ecommerce.decorator;

import com.ecommerce.model.Product;

/**
 * Abstract decorator for Product.
 * Implements Decorator Pattern to add additional features to products.
 * Follows Open/Closed Principle - open for extension, closed for modification.
 */
public abstract class ProductDecorator {
    protected Product product;

    /**
     * Constructor
     * @param product Product to decorate
     */
    public ProductDecorator(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        this.product = product;
    }

    /**
     * Gets the decorated price
     * @return Decorated price
     */
    public abstract double getPrice();

    /**
     * Gets the base product
     * @return Base product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Gets description with decoration info
     * @return Decorated description
     */
    public abstract String getDescription();
}