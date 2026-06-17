package com.epam.inventory.controller;

import com.epam.inventory.dto.ProductResponse;
import com.epam.inventory.exception.ProductNotFoundException;
import com.epam.inventory.exception.ProductServiceUnavailableException;
import com.epam.inventory.model.InventoryItem;
import com.epam.inventory.model.InventoryItemWithProduct;
import com.epam.inventory.service.InventoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryService inventoryService;

    @Autowired
    private ObjectMapper objectMapper;

    // ─────────────────────────────────────────────────────────────────────────
    // POST /inventory — success
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void addInventoryItem_returns201WithCreatedItem() throws Exception {
        InventoryItem input = new InventoryItem(null, 1L, "Warehouse A", 50);
        InventoryItem saved = new InventoryItem(1L, 1L, "Warehouse A", 50);

        when(inventoryService.addInventoryItem(any(InventoryItem.class))).thenReturn(saved);

        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.location").value("Warehouse A"))
                .andExpect(jsonPath("$.quantity").value(50));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /inventory — validation failures (400)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void addInventoryItem_returns400WhenProductIdIsNull() throws Exception {
        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"location\":\"Shelf A\",\"quantity\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void addInventoryItem_returns400WhenLocationIsBlank() throws Exception {
        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"location\":\"\",\"quantity\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void addInventoryItem_returns400WhenQuantityIsNegative() throws Exception {
        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"location\":\"Shelf A\",\"quantity\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /inventory — Feign failure edge cases
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void addInventoryItem_returns404WhenProductDoesNotExistInProductService() throws Exception {
        InventoryItem input = new InventoryItem(null, 999L, "Warehouse A", 10);

        when(inventoryService.addInventoryItem(any()))
                .thenThrow(new ProductNotFoundException("Product not found with id: 999"));

        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found with id: 999"));
    }

    @Test
    void addInventoryItem_returns503WhenProductServiceIsDown() throws Exception {
        InventoryItem input = new InventoryItem(null, 1L, "Warehouse A", 10);

        when(inventoryService.addInventoryItem(any()))
                .thenThrow(new ProductServiceUnavailableException(
                        "ProductService is currently unavailable. Please try again later.", null));

        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message")
                        .value("ProductService is currently unavailable. Please try again later."));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /inventory
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void getAllInventoryItems_returns200WithItemList() throws Exception {
        when(inventoryService.getAllInventoryItems()).thenReturn(Arrays.asList(
                new InventoryItem(1L, 1L, "Warehouse A", 50),
                new InventoryItem(2L, 2L, "Warehouse B", 30)
        ));

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].location").value("Warehouse A"))
                .andExpect(jsonPath("$[1].location").value("Warehouse B"));
    }

    @Test
    void getAllInventoryItems_returns200WithEmptyList() throws Exception {
        when(inventoryService.getAllInventoryItems()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /inventory/{id}
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void getInventoryItemById_returns200WhenFound() throws Exception {
        when(inventoryService.getInventoryItemById(1L))
                .thenReturn(Optional.of(new InventoryItem(1L, 1L, "Shelf A", 25)));

        mockMvc.perform(get("/inventory/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.location").value("Shelf A"));
    }

    @Test
    void getInventoryItemById_returns404WhenNotFound() throws Exception {
        when(inventoryService.getInventoryItemById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/inventory/99"))
                .andExpect(status().isNotFound());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /inventory/{id}/product — Feign-enriched response
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    void getInventoryItemWithProduct_returns200WithEnrichedView() throws Exception {
        ProductResponse product = new ProductResponse(1L, "Laptop", "High-end laptop", 1299.99);
        InventoryItemWithProduct enriched = new InventoryItemWithProduct(1L, "Warehouse A", 20, product);

        when(inventoryService.getInventoryItemWithProduct(1L)).thenReturn(Optional.of(enriched));

        mockMvc.perform(get("/inventory/1/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.location").value("Warehouse A"))
                .andExpect(jsonPath("$.quantity").value(20))
                .andExpect(jsonPath("$.product.name").value("Laptop"))
                .andExpect(jsonPath("$.product.price").value(1299.99));
    }

    @Test
    void getInventoryItemWithProduct_returns404WhenInventoryItemNotFound() throws Exception {
        when(inventoryService.getInventoryItemWithProduct(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/inventory/99/product"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getInventoryItemWithProduct_returns503WhenProductServiceIsDown() throws Exception {
        when(inventoryService.getInventoryItemWithProduct(1L))
                .thenThrow(new ProductServiceUnavailableException(
                        "ProductService is currently unavailable. Please try again later.", null));

        mockMvc.perform(get("/inventory/1/product"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message")
                        .value("ProductService is currently unavailable. Please try again later."));
    }

    @Test
    void getInventoryItemWithProduct_returns404WhenProductNoLongerExistsInProductService() throws Exception {
        when(inventoryService.getInventoryItemWithProduct(1L))
                .thenThrow(new ProductNotFoundException("Product not found with id: 1"));

        mockMvc.perform(get("/inventory/1/product"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found with id: 1"));
    }
}
