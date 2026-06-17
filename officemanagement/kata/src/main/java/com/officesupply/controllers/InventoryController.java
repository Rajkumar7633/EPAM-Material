package com.officesupply.controllers;

import com.officesupply.agents.InventoryAgent;
import com.officesupply.dto.StockCheckRequest;
import com.officesupply.dto.StockCheckResponse;
import com.officesupply.dto.StockUpdateRequest;
import com.officesupply.dto.StockUpdateResponse;
import com.officesupply.models.Inventory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryAgent inventoryAgent;

    public InventoryController(InventoryAgent inventoryAgent) {
        this.inventoryAgent = inventoryAgent;
    }

    /** Admin: view current inventory */
    @GetMapping("/all")
    public ResponseEntity<List<Inventory>> getAllInventory() {
        return ResponseEntity.ok(inventoryAgent.getAllInventory());
    }

    /** Check stock for a specific item */
    @PostMapping("/check")
    public ResponseEntity<?> checkStock(@RequestBody StockCheckRequest request) {
        if (request.getItemName() == null || request.getItemName().isBlank()) {
            return ResponseEntity.badRequest().body("Item name is required");
        }
        int available = inventoryAgent.checkStock(request.getItemName());
        return ResponseEntity.ok(new StockCheckResponse(request.getItemName(), available));
    }

    /** GET stock check by item name */
    @GetMapping("/check/{itemName}")
    public ResponseEntity<StockCheckResponse> checkStockByName(@PathVariable String itemName) {
        int available = inventoryAgent.checkStock(itemName);
        return ResponseEntity.ok(new StockCheckResponse(itemName, available));
    }

    /** Admin: update stock quantity */
    @PutMapping("/update")
    public ResponseEntity<?> updateStock(@RequestBody StockUpdateRequest request) {
        try {
            Inventory updated = inventoryAgent.updateStock(request.getItemName(), request.getQuantity());
            return ResponseEntity.ok(new StockUpdateResponse(
                    updated.getItemName(), -1, updated.getQuantity(), "Stock updated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    /** Admin: add new inventory item */
    @PostMapping("/add")
    public ResponseEntity<?> addItem(@RequestBody StockUpdateRequest request) {
        try {
            Inventory added = inventoryAgent.addItem(request.getItemName(), request.getQuantity());
            return ResponseEntity.ok(new StockUpdateResponse(
                    added.getItemName(), 0, added.getQuantity(), "Item added successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }
}
