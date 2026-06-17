package com.ecommerce.decorator;

import com.ecommerce.model.Product;

/**
 * CONCRETE DECORATOR: Discounted Product Implementation
 *
 * DESIGN PATTERN: Decorator Pattern
 * - Dynamically adds discount functionality to Product objects
 * - Wraps existing Product without modifying its structure
 * - Demonstrates Open/Closed Principle (extension without modification)
 * - Enables composition over inheritance
 *
 * SOLID PRINCIPLES:
 * - OPEN/CLOSED: Product class unchanged, functionality extended
 * - SINGLE RESPONSIBILITY: Discount logic separated from core Product
 * - LISKOV SUBSTITUTION: Can be used wherever Product is expected
 *
 * COMPOSITION OVER INHERITANCE:
 * - More flexible than subclassing for adding features
 * - Can combine multiple decorators (stackable discounts)
 * - Runtime decoration vs compile-time inheritance
 *
 * BUSINESS LOGIC: Price calculation with percentage discount
 */
public class DiscountedProduct extends ProductDecorator {

    // IMMUTABLE STATE: Discount percentage set at construction time
    private final double discountPercentage;

    /**
     * CONSTRUCTOR: Decorates a product with discount functionality
     *
     * VALIDATION: Ensures discount percentage is within valid range
     * COMPOSITION: Wraps the original product via parent constructor
     *
     * @param product The base product to decorate with discount
     * @param discountPercentage Discount percentage (0-100)
     * @throws IllegalArgumentException if discount percentage is invalid
     */
    public DiscountedProduct(Product product, double discountPercentage) {
        super(product); // COMPOSITION: Wrap the original product

        // BUSINESS RULE VALIDATION: Discount must be reasonable percentage
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        this.discountPercentage = discountPercentage;
    }

    /**
     * CALCULATES DISCOUNTED PRICE
     *
     * DECORATOR PATTERN: Overrides behavior to add discount calculation
     * POLYMORPHISM: Same method signature, enhanced behavior
     *
     * FORMULA: discounted_price = original_price * (1 - discount_percentage/100)
     *
     * @return Price after applying discount percentage
     */
    @Override
    public double getPrice() {
        double originalPrice = product.getPrice();
        // MATHEMATICAL CALCULATION: Apply percentage discount
        return originalPrice * (1 - discountPercentage / 100.0);
    }

    /**
     * Gets the discount amount
     * @return Amount of discount
     */
    public double getDiscountAmount() {
        return product.getPrice() * (discountPercentage / 100);
    }

    /**
     * Gets the discount percentage
     * @return Discount percentage
     */
    public double getDiscountPercentage() {
        return discountPercentage;
    }

    /**
     * Gets the original price
     * @return Original price before discount
     */
    public double getOriginalPrice() {
        return product.getPrice();
    }

    /**
     * Gets description with discount info
     * @return Description including discount details
     */
    @Override
    public String getDescription() {
        return product.getName() + " (Original: $" + 
               String.format("%.2f", getOriginalPrice()) + 
               ", Discount: " + discountPercentage + "%, " +
               "Discounted: $" + String.format("%.2f", getPrice()) + ")";
    }

    @Override
    public String toString() {
        return "DiscountedProduct{" +
                "product=" + product.getName() +
                ", originalPrice=" + getOriginalPrice() +
                ", discountPercentage=" + discountPercentage +
                ", discountedPrice=" + getPrice() +
                '}';
    }
}
