package com.officesupply.agents;

import com.officesupply.models.Inventory;
import com.officesupply.repositories.InventoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InventoryAgent {

    private final InventoryRepository inventoryRepository;
    private final AuditAgent auditAgent;

    public InventoryAgent(InventoryRepository inventoryRepository, AuditAgent auditAgent) {
        this.inventoryRepository = inventoryRepository;
        this.auditAgent = auditAgent;
    }

    public int checkStock(String itemName) {
        Optional<Inventory> item = inventoryRepository.findByItemNameIgnoreCase(itemName);
        int qty = item.map(Inventory::getQuantity).orElse(0);
        auditAgent.logAction("STOCK_CHECKED", "SYSTEM", itemName + ": " + qty + " units available");
        return qty;
    }

    public boolean deductStock(String itemName, int quantity) {
        Optional<Inventory> itemOpt = inventoryRepository.findByItemNameIgnoreCase(itemName);
        if (itemOpt.isEmpty()) return false;

        Inventory item = itemOpt.get();
        if (item.getQuantity() < quantity) return false;

        item.setQuantity(item.getQuantity() - quantity);
        inventoryRepository.save(item);
        auditAgent.logAction("STOCK_DEDUCTED", "SYSTEM",
                itemName + ": deducted " + quantity + ", remaining: " + item.getQuantity());
        return true;
    }

    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public Inventory updateStock(String itemName, int newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        Optional<Inventory> itemOpt = inventoryRepository.findByItemNameIgnoreCase(itemName);
        if (itemOpt.isEmpty()) {
            throw new RuntimeException("Item not found: " + itemName);
        }
        Inventory item = itemOpt.get();
        int oldQty = item.getQuantity();
        item.setQuantity(newQuantity);
        inventoryRepository.save(item);
        auditAgent.logAction("STOCK_UPDATED", "SYSTEM",
                itemName + ": " + oldQty + " → " + newQuantity);
        return item;
    }

    public Inventory addItem(String itemName, int quantity) {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        Optional<Inventory> existing = inventoryRepository.findByItemNameIgnoreCase(itemName);
        if (existing.isPresent()) {
            throw new RuntimeException("Item already exists: " + itemName);
        }
        Inventory item = new Inventory();
        item.setItemName(itemName);
        item.setQuantity(quantity);
        Inventory saved = inventoryRepository.save(item);
        auditAgent.logAction("ITEM_ADDED", "SYSTEM", itemName + ": " + quantity + " units");
        return saved;
    }
}
