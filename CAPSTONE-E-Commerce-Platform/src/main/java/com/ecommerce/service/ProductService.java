package com.ecommerce.service;
import com.ecommerce.model.Product;
import com.ecommerce.strategy.SearchStrategy;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Product service implementation with Strategy pattern for search operations.
 */
public class ProductService implements IProductService {

    // DATA STORAGE: In-memory repository using HashMap for O(1) access
    private final Map<String, Product> products;

    /**
     * Constructor initializes the product repository.
     */
    public ProductService() {
        this.products = new HashMap<>();
    }

    /**
     * Adds a product to the catalog.
     * @param product Product to add
     * @throws IllegalArgumentException if product is null or ID exists
     */
    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (products.containsKey(product.getId())) {
            throw new IllegalArgumentException("Product with ID " + product.getId() + " already exists");
        }
        products.put(product.getId(), product);
    }

    /**
     * Updates an existing product.
     * @param productId Product ID to update
     * @param updatedProduct Updated product details
     * @return Updated product
     * @throws IllegalArgumentException if product not found
     */
    public Product updateProduct(String productId, Product updatedProduct) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be null or empty");
        }
        if (updatedProduct == null) {
            throw new IllegalArgumentException("Updated product cannot be null");
        }
        if (!products.containsKey(productId)) {
            throw new IllegalArgumentException("Product with ID " + productId + " not found");
        }
        
        Product existingProduct = products.get(productId);
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStock(updatedProduct.getStock());
        existingProduct.setDescription(updatedProduct.getDescription());
        
        return existingProduct;
    }

    /**
     * Deletes a product from catalog
     * @param productId Product ID to delete
     * @return true if deleted, false if not found
     */
    public boolean deleteProduct(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be null or empty");
        }
        return products.remove(productId) != null;
    }

    /**
     * Retrieves product by ID using Optional (Java 8 feature)
     * @param productId Product ID to find
     * @return Optional containing product if found
     */
    public Optional<Product> getProductById(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(products.get(productId));
    }

    /**
     * Retrieves all products
     * @return Unmodifiable list of all products
     */
    public List<Product> getAllProducts() {
        return Collections.unmodifiableList(new ArrayList<>(products.values()));
    }

    /**
     * SEARCHES PRODUCTS USING STRATEGY PATTERN
     *
     * DESIGN PATTERN: Strategy Pattern Implementation
     * - Allows interchangeable search algorithms at runtime
     * - Demonstrates Open/Closed Principle (extendable without modification)
     * - Shows Dependency Inversion (depends on abstraction, not concretions)
     * - Enables Liskov Substitution (any SearchStrategy works here)
     *
     * POLYMORPHISM: Method accepts any SearchStrategy implementation
     *
     * @param strategy The search strategy to execute
     * @return List of products matching the strategy's criteria
     */
    public List<Product> searchProducts(SearchStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Search strategy cannot be null");
        }
        return strategy.search(new ArrayList<>(products.values()));
    }

    /**
     * SEARCHES PRODUCTS BY NAME USING STREAM API AND LAMBDAS
     *
     * JAVA 8 FEATURES DEMONSTRATION:
     * - STREAM API: Functional data processing pipeline
     * - LAMBDA EXPRESSIONS: Inline predicate functions
     * - METHOD CHAINING: filter().collect() fluent interface
     * - CASE-INSENSITIVE SEARCH: String manipulation with lambdas
     *
     * FUNCTIONAL PROGRAMMING: Declarative approach vs imperative loops
     * IMMUTABILITY: Stream operations don't modify source collection
     *
     * @param name Product name to search (case-insensitive partial match)
     * @return List of products whose names contain the search term
     */
    public List<Product> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        String searchTerm = name.toLowerCase().trim();
        return products.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(searchTerm))
                .collect(Collectors.toList());
    }

    /**
     * Searches products by category using Stream API
     * @param category Category to search
     * @return List of matching products
     */
    public List<Product> searchByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        String searchCategory = category.toLowerCase().trim();
        return products.values().stream()
                .filter(p -> p.getCategory().toLowerCase().equals(searchCategory))
                .collect(Collectors.toList());
    }

    /**
     * Searches products by price range using Stream API
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @return List of matching products
     */
    public List<Product> searchByPriceRange(double minPrice, double maxPrice) {
        if (minPrice < 0 || maxPrice < 0) {
            throw new IllegalArgumentException("Price range cannot be negative");
        }
        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("Minimum price cannot exceed maximum price");
        }
        
        return products.values().stream()
                .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                .collect(Collectors.toList());
    }

    /**
     * Gets products with low stock (less than specified threshold)
     * @param threshold Stock threshold
     * @return List of low-stock products
     */
    public List<Product> getLowStockProducts(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold cannot be negative");
        }
        
        return products.values().stream()
                .filter(p -> p.getStock() < threshold)
                .collect(Collectors.toList());
    }

    /**
     * Gets products sorted by price
     * @param ascending true for ascending order, false for descending
     * @return Sorted list of products
     */
    public List<Product> getProductsSortedByPrice(boolean ascending) {
        Comparator<Product> comparator = Comparator.comparingDouble(Product::getPrice);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        
        return products.values().stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * Checks if product exists
     * @param productId Product ID to check
     * @return true if product exists
     */
    public boolean productExists(String productId) {
        return productId != null && products.containsKey(productId);
    }

    /**
     * Gets total count of products
     * @return Total number of products
     */
    public int getProductCount() {
        return products.size();
    }

    /**
     * Clears all products (useful for testing)
     */
    public void clearAll() {
        products.clear();
    }
}