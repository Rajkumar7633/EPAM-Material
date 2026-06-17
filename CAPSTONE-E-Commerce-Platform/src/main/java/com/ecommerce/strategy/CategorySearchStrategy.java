package com.ecommerce.strategy;

import com.ecommerce.strategy.SearchStrategy;

import com.ecommerce.model.Product;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete strategy for searching products by category.
 * Implements Strategy Pattern.
 */
public class CategorySearchStrategy implements SearchStrategy {
    private final String category;

    /**
     * Constructor
     * @param category Category to search for
     */
    public CategorySearchStrategy(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be null or empty");
        }
        this.category = category.toLowerCase().trim();
    }

    /**
     * Searches products by category using Stream API and Lambda
     * @param products List of products to search
     * @return List of products in the specified category (case-insensitive)
     */
    @Override
    public List<Product> search(List<Product> products) {
        if (products == null) {
            return List.of();
        }

        return products.stream()
                .filter(product -> product.getCategory().toLowerCase().equals(category))
                .collect(Collectors.toList());
    }

    /**
     * Gets the search category
     * @return Search category
     */
    public String getCategory() {
        return category;
    }
}
