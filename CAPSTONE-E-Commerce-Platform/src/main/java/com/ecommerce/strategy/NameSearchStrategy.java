package com.ecommerce.strategy;

import com.ecommerce.model.Product;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CONCRETE STRATEGY IMPLEMENTATION: Name-based Product Search
 *
 * DESIGN PATTERN: Strategy Pattern - Concrete Strategy
 * - Implements specific search algorithm for product names
 * - Can be used interchangeably with other SearchStrategy implementations
 * - Demonstrates Liskov Substitution Principle
 *
 * JAVA 8 FEATURES:
 * - STREAM API: Functional data processing
 * - LAMBDA EXPRESSIONS: Inline filter predicates
 * - METHOD REFERENCES: String.toLowerCase() for case-insensitive search
 * - IMMUTABLE STATE: searchTerm is final and processed once
 *
 * ALGORITHM: Case-insensitive partial string matching
 * EFFICIENCY: O(n) where n is number of products
 */
public class NameSearchStrategy implements SearchStrategy {

    // IMMUTABLE STATE: Search term is processed once and never changes
    private final String searchTerm;

    /**
     * CONSTRUCTOR: Initializes search strategy with validation
     *
     * BUSINESS RULES:
     * - Search term cannot be null or empty
     * - Pre-processing: Convert to lowercase and trim for case-insensitive search
     *
     * @param searchTerm The term to search for in product names
     * @throws IllegalArgumentException if searchTerm is null or empty
     */
    public NameSearchStrategy(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            throw new IllegalArgumentException("Search term cannot be null or empty");
        }
        // PRE-PROCESSING: Normalize search term for case-insensitive matching
        this.searchTerm = searchTerm.toLowerCase().trim();
    }

    /**
     * EXECUTES NAME-BASED SEARCH ALGORITHM
     *
     * STREAM PROCESSING PIPELINE:
     * 1. Convert product list to stream
     * 2. Filter products whose names contain search term (case-insensitive)
     * 3. Collect results into new list
     *
     * FUNCTIONAL PROGRAMMING: Declarative approach using lambdas
     * IMMUTABILITY: Original list unchanged, new list returned
     *
     * @param products Complete list of products to search through
     * @return Filtered list containing products with matching names
     */
    @Override
    public List<Product> search(List<Product> products) {
        if (products == null) {
            return List.of(); // Return empty list for null input
        }

        return products.stream()
                // LAMBDA FILTER: Case-insensitive partial name matching
                .filter(product -> product.getName().toLowerCase().contains(searchTerm))
                // COLLECT: Gather matching products into new list
                .collect(Collectors.toList());
    }

    /**
     * Gets the search term
     * @return Search term
     */
    public String getSearchTerm() {
        return searchTerm;
    }
}
