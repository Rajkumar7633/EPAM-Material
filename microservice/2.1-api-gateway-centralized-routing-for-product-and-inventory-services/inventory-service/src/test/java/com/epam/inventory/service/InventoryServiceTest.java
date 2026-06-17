package com.epam.inventory.service;

import com.epam.inventory.client.ProductFeignClient;
import com.epam.inventory.dto.ProductResponse;
import com.epam.inventory.exception.ProductNotFoundException;
import com.epam.inventory.exception.ProductServiceUnavailableException;
import com.epam.inventory.model.InventoryItem;
import com.epam.inventory.model.InventoryItemWithProduct;
import com.epam.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventoryServiceTest {

    private InventoryService inventoryService;
    private ProductFeignClient productFeignClient;

    // Reusable product stubs
    private static final ProductResponse LAPTOP = new ProductResponse(1L, "Laptop", "High-end laptop", 1299.99);
    private static final ProductResponse PHONE  = new ProductResponse(2L, "Phone",  "Smartphone",      799.99);

    @BeforeEach
    void setUp() {
        productFeignClient = mock(ProductFeignClient.class);
        inventoryService = new InventoryService(new InventoryRepository(), productFeignClient);

        // Default stubs: productId 1 and 2 exist in ProductService
        when(productFeignClient.getProductById(1L)).thenReturn(LAPTOP);
        when(productFeignClient.getProductById(2L)).thenReturn(PHONE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // addInventoryItem — happy paths
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void addInventoryItem_assignsIdAndReturnsItem() {
        InventoryItem saved = inventoryService.addInventoryItem(new InventoryItem(null, 1L, "Warehouse A", 50));

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getProductId());
        assertEquals("Warehouse A", saved.getLocation());
        assertEquals(50, saved.getQuantity());
    }

    @Test
    void addInventoryItem_ignoresClientSuppliedId() {
        InventoryItem saved = inventoryService.addInventoryItem(new InventoryItem(999L, 1L, "Shelf B", 10));

        assertNotNull(saved.getId());
        assertNotEquals(999L, saved.getId());
    }

    @Test
    void addInventoryItem_eachItemGetsUniqueId() {
        InventoryItem first  = inventoryService.addInventoryItem(new InventoryItem(null, 1L, "Shelf A", 5));
        InventoryItem second = inventoryService.addInventoryItem(new InventoryItem(null, 1L, "Shelf B", 10));

        assertNotEquals(first.getId(), second.getId());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // addInventoryItem — Feign failure edge cases
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void addInventoryItem_throwsProductNotFoundException_whenProductDoesNotExist() {
        when(productFeignClient.getProductById(999L))
                .thenThrow(new ProductNotFoundException("Product not found with id: 999"));

        assertThrows(ProductNotFoundException.class, () ->
                inventoryService.addInventoryItem(new InventoryItem(null, 999L, "Shelf", 10)));

        verify(productFeignClient).getProductById(999L);
        // Repository must NOT be touched when product validation fails
    }

    @Test
    void addInventoryItem_throwsProductServiceUnavailableException_whenServiceIsDown() {
        when(productFeignClient.getProductById(1L))
                .thenThrow(new ProductServiceUnavailableException("ProductService is currently unavailable.", null));

        assertThrows(ProductServiceUnavailableException.class, () ->
                inventoryService.addInventoryItem(new InventoryItem(null, 1L, "Shelf", 10)));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getAllInventoryItems
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void getAllInventoryItems_returnsAllAddedItems() {
        inventoryService.addInventoryItem(new InventoryItem(null, 1L, "Warehouse A", 50));
        inventoryService.addInventoryItem(new InventoryItem(null, 2L, "Warehouse B", 30));

        assertEquals(2, inventoryService.getAllInventoryItems().size());
    }

    @Test
    void getAllInventoryItems_returnsEmptyListWhenNoItems() {
        List<InventoryItem> items = inventoryService.getAllInventoryItems();

        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getInventoryItemById
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void getInventoryItemById_returnsCorrectItem() {
        InventoryItem saved = inventoryService.addInventoryItem(new InventoryItem(null, 1L, "Shelf C", 15));

        Optional<InventoryItem> found = inventoryService.getInventoryItemById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Shelf C", found.get().getLocation());
    }

    @Test
    void getInventoryItemById_returnsEmptyWhenNotFound() {
        assertFalse(inventoryService.getInventoryItemById(999L).isPresent());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getInventoryItemWithProduct — Feign Client integration
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void getInventoryItemWithProduct_returnsEnrichedView() {
        InventoryItem saved = inventoryService.addInventoryItem(new InventoryItem(null, 1L, "Warehouse A", 20));

        Optional<InventoryItemWithProduct> result = inventoryService.getInventoryItemWithProduct(saved.getId());

        assertTrue(result.isPresent());
        assertEquals("Warehouse A", result.get().getLocation());
        assertEquals(20, result.get().getQuantity());
        assertNotNull(result.get().getProduct());
        assertEquals("Laptop", result.get().getProduct().getName());
        assertEquals(1299.99, result.get().getProduct().getPrice());
        // getProductById called once for validation (addInventoryItem) + once for enrichment
        verify(productFeignClient, times(2)).getProductById(1L);
    }

    @Test
    void getInventoryItemWithProduct_returnsEmptyWhenInventoryItemNotFound() {
        Optional<InventoryItemWithProduct> result = inventoryService.getInventoryItemWithProduct(999L);

        assertFalse(result.isPresent());
        // Feign must NOT be called if the inventory item itself doesn't exist
        verify(productFeignClient, never()).getProductById(anyLong());
    }

    @Test
    void getInventoryItemWithProduct_throwsProductServiceUnavailableException_whenServiceIsDown() {
        InventoryItem saved = inventoryService.addInventoryItem(new InventoryItem(null, 1L, "Shelf", 5));

        // ProductService goes down after the item was saved
        when(productFeignClient.getProductById(1L))
                .thenThrow(new ProductServiceUnavailableException("ProductService is currently unavailable.", null));

        assertThrows(ProductServiceUnavailableException.class, () ->
                inventoryService.getInventoryItemWithProduct(saved.getId()));
    }
}
