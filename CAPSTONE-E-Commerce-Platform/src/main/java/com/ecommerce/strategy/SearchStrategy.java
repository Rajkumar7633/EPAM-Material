package com.ecommerce.strategy;

import com.ecommerce.model.Product;

import java.util.List;

/**
 * STRATEGY PATTERN: Search Strategy Interface
 *
 * DESIGN PATTERN: Strategy Pattern
 * - Defines a family of interchangeable algorithms (search strategies)
 * - Allows clients to choose algorithm at runtime
 * - Enables Open/Closed Principle (new strategies without modifying existing code)
 * - Supports Liskov Substitution (any implementation can be used interchangeably)
 *
 * SOLID PRINCIPLES:
 * - INTERFACE SEGREGATION: Single method interface, focused responsibility
 * - DEPENDENCY INVERSION: High-level modules depend on this abstraction
 *
 * JAVA 8 FEATURES:
 * - @FunctionalInterface: Marks this as a functional interface (single abstract method)
 * - Enables lambda expressions and method references for strategy implementation
 * - Supports functional programming approach to strategy definition
 *
 * POLYMORPHISM: All implementations can be used wherever SearchStrategy is expected
 * ABSTRACTION: Hides implementation details of different search algorithms
 */
@FunctionalInterface
public interface SearchStrategy {

    /**
     * EXECUTES SEARCH ALGORITHM
     *
     * CONTRACT: Implementations must provide their specific search logic
     * POLYMORPHISM: Same method signature, different behaviors
     *
     * @param products List of all products to search through
     * @return Filtered list of products matching the strategy's criteria
     */
    List<Product> search(List<Product> products);
}
