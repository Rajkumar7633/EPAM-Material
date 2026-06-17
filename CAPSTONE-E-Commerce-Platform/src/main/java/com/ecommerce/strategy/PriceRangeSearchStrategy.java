package com.ecommerce.strategy;

import com.ecommerce.model.Product;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete strategy for searching products by price range.
 * Implements Strategy Pattern.
 */
public class PriceRangeSearchStrategy implements SearchStrategy {
    private final double minPrice;
    private final double maxPrice;

    /**
     * Constructor
     * @param minPrice Minimum price (inclusive)
     * @param maxPrice Maximum price (inclusive)
     */
    public PriceRangeSearchStrategy(double minPrice, double maxPrice) {
        if (minPrice < 0 || maxPrice < 0) {
            throw new IllegalArgumentException("Price range cannot be negative");
        }
        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("Minimum price cannot exceed maximum price");
        }
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    /**
     * Searches products by price range using Stream API and Lambda
     * @param products List of products to search
     * @return List of products within price range
     */
    @Override
    public List<Product> search(List<Product> products) {
        if (products == null) {
            throw new IllegalArgumentException("Product list cannot be null");
        }
        
        return products.stream()
                .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                .collect(Collectors.toList());
    }
}
