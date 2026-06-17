package com.epam.campus.repository;

import com.epam.campus.model.Product;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory repository for {@link Product} entities.
 * Uses a {@link ConcurrentHashMap} for thread-safe storage and an
 * {@link AtomicLong} for auto-incrementing ID generation.
 */
@Repository
public class ProductRepository {

    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Persists a product. If the product has no ID set, a unique ID is
     * auto-generated before saving.
     *
     * @param product the product to save (must not be {@code null})
     * @return the saved product with its assigned ID
     */
    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idGenerator.getAndIncrement());
        }
        store.put(product.getId(), product);
        return product;
    }

    /**
     * Returns all products currently held in the store.
     *
     * @return a new list containing all stored products; never {@code null}
     */
    public List<Product> findAll() {
        return new ArrayList<>(store.values());
    }

    /**
     * Looks up a product by its unique ID.
     *
     * @param id the product ID to search for
     * @return an {@link Optional} containing the product, or empty if not found
     */
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }
}
