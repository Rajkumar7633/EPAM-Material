package com.epam.inventory.repository;

import com.epam.inventory.model.InventoryItem;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory repository for {@link InventoryItem} entities.
 * Uses a {@link ConcurrentHashMap} for thread-safe storage and an
 * {@link AtomicLong} for auto-incrementing ID generation.
 */
@Repository
public class InventoryRepository {

    private final Map<Long, InventoryItem> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Persists an inventory item. If the item has no ID set, a unique ID is
     * auto-generated before saving.
     *
     * @param item the inventory item to save (must not be {@code null})
     * @return the saved item with its assigned ID
     */
    public InventoryItem save(InventoryItem item) {
        if (item.getId() == null) {
            item.setId(idGenerator.getAndIncrement());
        }
        store.put(item.getId(), item);
        return item;
    }

    /**
     * Returns all inventory items currently held in the store.
     *
     * @return a new list containing all stored items; never {@code null}
     */
    public List<InventoryItem> findAll() {
        return new ArrayList<>(store.values());
    }

    /**
     * Looks up an inventory item by its unique ID.
     *
     * @param id the inventory item ID to search for
     * @return an {@link Optional} containing the item, or empty if not found
     */
    public Optional<InventoryItem> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }
}
