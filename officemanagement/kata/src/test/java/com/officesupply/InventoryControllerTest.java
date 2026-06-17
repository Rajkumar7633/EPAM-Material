package com.officesupply;

import com.officesupply.agents.InventoryAgent;
import com.officesupply.controllers.InventoryController;
import com.officesupply.dto.StockUpdateRequest;
import com.officesupply.models.Inventory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("InventoryController Tests")
public class InventoryControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Mock private InventoryAgent inventoryAgent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new InventoryController(inventoryAgent)).build();
    }

    private Inventory buildInventory(String name, int qty) {
        Inventory inv = new Inventory();
        inv.setId(1L);
        inv.setItemName(name);
        inv.setQuantity(qty);
        return inv;
    }

    // ========== GET /api/inventory/all ==========

    @Test
    @DisplayName("getAllInventory: returns list of all items")
    void testGetAllInventory() throws Exception {
        when(inventoryAgent.getAllInventory())
                .thenReturn(List.of(buildInventory("Pens", 100), buildInventory("Notebooks", 50)));

        mockMvc.perform(get("/api/inventory/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].itemName").value("Pens"));
    }

    // ========== POST /api/inventory/check ==========

    @Test
    @DisplayName("checkStock: null item name returns 400")
    void testCheckStock_nullItemName() throws Exception {
        mockMvc.perform(post("/api/inventory/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemName\": null}"))
                .andExpect(status().isBadRequest());
    }

    // ========== PUT /api/inventory/update ==========

    @Test
    @DisplayName("updateStock: success returns updated item")
    void testUpdateStock_success() throws Exception {
        Inventory updated = buildInventory("Pens", 200);
        when(inventoryAgent.updateStock("Pens", 200)).thenReturn(updated);

        StockUpdateRequest request = new StockUpdateRequest();
        request.setItemName("Pens");
        request.setQuantity(200);

        mockMvc.perform(put("/api/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemName").value("Pens"))
                .andExpect(jsonPath("$.message").value("Stock updated successfully"));
    }

    @Test
    @DisplayName("updateStock: bad request on IllegalArgumentException")
    void testUpdateStock_badRequest() throws Exception {
        when(inventoryAgent.updateStock(anyString(), anyInt()))
                .thenThrow(new IllegalArgumentException("Quantity cannot be negative"));

        StockUpdateRequest request = new StockUpdateRequest();
        request.setItemName("Pens");
        request.setQuantity(-5);

        mockMvc.perform(put("/api/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("updateStock: 404 on RuntimeException (item not found)")
    void testUpdateStock_notFound() throws Exception {
        when(inventoryAgent.updateStock(anyString(), anyInt()))
                .thenThrow(new RuntimeException("Item not found: Ghost"));

        StockUpdateRequest request = new StockUpdateRequest();
        request.setItemName("Ghost");
        request.setQuantity(100);

        mockMvc.perform(put("/api/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ========== POST /api/inventory/add ==========

    @Test
    @DisplayName("addItem: success returns new item")
    void testAddItem_success() throws Exception {
        Inventory added = buildInventory("Stapler", 25);
        when(inventoryAgent.addItem("Stapler", 25)).thenReturn(added);

        StockUpdateRequest request = new StockUpdateRequest();
        request.setItemName("Stapler");
        request.setQuantity(25);

        mockMvc.perform(post("/api/inventory/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemName").value("Stapler"))
                .andExpect(jsonPath("$.message").value("Item added successfully"));
    }

    @Test
    @DisplayName("addItem: bad request on IllegalArgumentException")
    void testAddItem_badRequest() throws Exception {
        when(inventoryAgent.addItem(anyString(), anyInt()))
                .thenThrow(new IllegalArgumentException("Item name is required"));

        StockUpdateRequest request = new StockUpdateRequest();
        request.setItemName("");
        request.setQuantity(10);

        mockMvc.perform(post("/api/inventory/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("addItem: 409 on RuntimeException (item already exists)")
    void testAddItem_conflict() throws Exception {
        when(inventoryAgent.addItem(anyString(), anyInt()))
                .thenThrow(new RuntimeException("Item already exists: Pens"));

        StockUpdateRequest request = new StockUpdateRequest();
        request.setItemName("Pens");
        request.setQuantity(10);

        mockMvc.perform(post("/api/inventory/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
}
