package com.epam.inventory.controller;

import com.epam.inventory.model.InventoryItem;
import com.epam.inventory.model.InventoryItemWithProduct;
import com.epam.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing CRUD endpoints for the InventoryService microservice.
 *
 * <ul>
 *   <li>POST /inventory                   — create a new inventory item</li>
 *   <li>GET  /inventory                   — retrieve all inventory items</li>
 *   <li>GET  /inventory/{id}              — retrieve an inventory item by ID</li>
 *   <li>GET  /inventory/{id}/product      — retrieve inventory item enriched with product details (Feign call)</li>
 * </ul>
 */
@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private static final Logger logger = LoggerFactory.getLogger(InventoryController.class);

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Creates a new inventory item from the validated request body.
     *
     * @param item the inventory data to create (productId, location, and non-negative quantity required)
     * @return {@code 201 Created} with the saved item, or {@code 400 Bad Request} on validation failure
     */
    @PostMapping
    public ResponseEntity<InventoryItem> addInventoryItem(@Valid @RequestBody InventoryItem item) {
        logger.info("Request to create inventory item for productId={}", item.getProductId());
        InventoryItem saved = inventoryService.addInventoryItem(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Returns all inventory items currently stored in the service.
     *
     * @return {@code 200 OK} with a (possibly empty) list of inventory items
     */
    @GetMapping
    public ResponseEntity<List<InventoryItem>> getAllInventoryItems() {
        logger.info("Request to fetch all inventory items");
        return ResponseEntity.ok(inventoryService.getAllInventoryItems());
    }

    /**
     * Returns the inventory item with the given ID.
     *
     * @param id the inventory item ID path variable
     * @return {@code 200 OK} with the item, or {@code 404 Not Found} if absent
     */
    @GetMapping("/{id}")
    public ResponseEntity<InventoryItem> getInventoryItemById(@PathVariable Long id) {
        logger.info("Request to fetch inventory item with id={}", id);
        return inventoryService.getInventoryItemById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Returns the inventory item enriched with full product details fetched from
     * ProductService via Feign Client.
     *
     * @param id the inventory item ID path variable
     * @return {@code 200 OK} with the enriched view, or {@code 404 Not Found} if the inventory item is absent
     */
    @GetMapping("/{id}/product")
    public ResponseEntity<InventoryItemWithProduct> getInventoryItemWithProduct(@PathVariable Long id) {
        logger.info("Request to fetch inventory item with product details for id={}", id);
        return inventoryService.getInventoryItemWithProduct(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
