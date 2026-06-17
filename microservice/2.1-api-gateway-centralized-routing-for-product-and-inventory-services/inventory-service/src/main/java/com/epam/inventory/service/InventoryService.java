package com.epam.inventory.service;

import com.epam.inventory.client.ProductFeignClient;
import com.epam.inventory.dto.ProductResponse;
import com.epam.inventory.model.InventoryItem;
import com.epam.inventory.model.InventoryItemWithProduct;
import com.epam.inventory.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Business logic layer for the InventoryService microservice.
 *
 * <p>Uses {@link ProductFeignClient} to:
 * <ul>
 *   <li>Validate that a product exists in ProductService before creating an inventory record.</li>
 *   <li>Enrich inventory responses with full product details via {@code GET /inventory/{id}/product}.</li>
 * </ul>
 *
 * <p>When ProductService is unreachable or returns 404, the Resilience4j-backed
 * fallback factory translates the failure into a typed exception
 * ({@code ProductNotFoundException} or {@code ProductServiceUnavailableException})
 * which propagates up to {@link com.epam.inventory.exception.GlobalExceptionHandler}.
 */
@Service
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);

    private final InventoryRepository inventoryRepository;
    private final ProductFeignClient productFeignClient;

    public InventoryService(InventoryRepository inventoryRepository,
                            ProductFeignClient productFeignClient) {
        this.inventoryRepository = inventoryRepository;
        this.productFeignClient = productFeignClient;
    }

    /**
     * Creates a new inventory item.
     *
     * <p>Before saving, validates that the referenced product actually exists in
     * ProductService by calling {@code productFeignClient.getProductById}. If the
     * product is not found, a {@code ProductNotFoundException} is thrown. If
     * ProductService is unreachable, a {@code ProductServiceUnavailableException}
     * is thrown. Both are handled by the global exception handler.
     *
     * @param item the inventory item to persist (id is always auto-generated)
     * @return the saved item with its auto-generated ID
     */
    public InventoryItem addInventoryItem(InventoryItem item) {
        logger.info("Validating product existence for productId={} via Feign Client", item.getProductId());
        // Throws ProductNotFoundException (404) or ProductServiceUnavailableException (5xx/down)
        productFeignClient.getProductById(item.getProductId());

        item.setId(null); // always auto-generate; prevents duplicate-ID collisions
        InventoryItem saved = inventoryRepository.save(item);
        logger.info("Inventory item created with id={}, productId={}", saved.getId(), saved.getProductId());
        return saved;
    }

    /**
     * Returns all inventory items in the store.
     *
     * @return list of all inventory items; never {@code null}
     */
    public List<InventoryItem> getAllInventoryItems() {
        List<InventoryItem> items = inventoryRepository.findAll();
        logger.info("Fetched {} inventory item(s)", items.size());
        return items;
    }

    /**
     * Retrieves an inventory item by its unique ID.
     *
     * @param id the inventory item ID to look up
     * @return an {@link Optional} containing the item, or empty if not found
     */
    public Optional<InventoryItem> getInventoryItemById(Long id) {
        Optional<InventoryItem> item = inventoryRepository.findById(id);
        if (item.isPresent()) {
            logger.info("Inventory item found with id={}", id);
        } else {
            logger.warn("Inventory item not found with id={}", id);
        }
        return item;
    }

    /**
     * Retrieves an inventory item enriched with full product details from ProductService.
     *
     * <p>Makes a Feign Client call to {@code product-service} to fetch the product,
     * then combines it with the local inventory record into an
     * {@link InventoryItemWithProduct} response.
     *
     * <p>If ProductService is down or the product no longer exists, the fallback
     * factory throws a typed exception that the global handler maps to 503 or 404.
     *
     * @param id the inventory item ID to look up
     * @return an {@link Optional} containing the enriched view, or empty if the inventory item is absent
     */
    public Optional<InventoryItemWithProduct> getInventoryItemWithProduct(Long id) {
        return inventoryRepository.findById(id).map(item -> {
            logger.info("Fetching product details for productId={} via Feign Client", item.getProductId());
            ProductResponse product = productFeignClient.getProductById(item.getProductId());
            return new InventoryItemWithProduct(item.getId(), item.getLocation(), item.getQuantity(), product);
        });
    }
}
