package com.officesupply;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.officesupply.dto.StockCheckRequest;
import com.officesupply.dto.StockUpdateRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = org.epam.kata.KataApplication.class)
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("InventoryAgent Integration Tests")
public class InventoryIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    // ========== CHECK STOCK TESTS ==========

    @Test
    @Order(1)
    @DisplayName("POST /api/inventory/check - check stock for existing item (Pen)")
    void testCheckStock_existingItem() throws Exception {
        StockCheckRequest request = new StockCheckRequest();
        request.setItemName("Pen");

        mockMvc.perform(post("/api/inventory/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemName").value("Pen"))
                .andExpect(jsonPath("$.available").isNumber());
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/inventory/check - check stock for non-existent item returns 0")
    void testCheckStock_nonExistentItem() throws Exception {
        StockCheckRequest request = new StockCheckRequest();
        request.setItemName("NonExistentItem12345");

        mockMvc.perform(post("/api/inventory/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(0));
    }

    @Test
    @Order(3)
    @DisplayName("POST /api/inventory/check - blank item name returns 400")
    void testCheckStock_blankItemName() throws Exception {
        StockCheckRequest request = new StockCheckRequest();
        request.setItemName("");

        mockMvc.perform(post("/api/inventory/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/inventory/check/{itemName} - check stock by path variable")
    void testCheckStock_getByName() throws Exception {
        mockMvc.perform(get("/api/inventory/check/Pen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemName").value("Pen"))
                .andExpect(jsonPath("$.available").isNumber());
    }

    // ========== ADD ITEM TESTS ==========

    @Test
    @Order(5)
    @DisplayName("POST /api/inventory/add - add new item (needs auth - returns 401 without token)")
    void testAddItem_noAuth() throws Exception {
        StockUpdateRequest request = new StockUpdateRequest();
        request.setItemName("Tape");
        request.setQuantity(30);

        mockMvc.perform(post("/api/inventory/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ========== UPDATE STOCK TESTS ==========

    @Test
    @Order(6)
    @DisplayName("PUT /api/inventory/update - update stock (needs auth - returns 401 without token)")
    void testUpdateStock_noAuth() throws Exception {
        StockUpdateRequest request = new StockUpdateRequest();
        request.setItemName("Pen");
        request.setQuantity(200);

        mockMvc.perform(put("/api/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ========== FULL PIPELINE: Check → Update → Check Again ==========

    @Test
    @Order(10)
    @DisplayName("Full Pipeline: check stock for seeded item via GET endpoint")
    void testFullPipeline_checkSeededItem() throws Exception {
        // Check Pen stock (should be seeded)
        mockMvc.perform(get("/api/inventory/check/Pen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemName").value("Pen"))
                .andExpect(jsonPath("$.available").isNumber());
    }
}
