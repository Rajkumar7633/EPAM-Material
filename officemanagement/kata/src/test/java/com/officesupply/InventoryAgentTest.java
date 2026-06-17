package com.officesupply;

import com.officesupply.agents.AuditAgent;
import com.officesupply.agents.InventoryAgent;
import com.officesupply.models.Inventory;
import com.officesupply.repositories.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("InventoryAgent Tests")
public class InventoryAgentTest {

    @Mock
    private InventoryRepository inventoryRepository;
    @Mock
    private AuditAgent auditAgent;

    @InjectMocks
    private InventoryAgent inventoryAgent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        doNothing().when(auditAgent).logAction(anyString(), anyString(), anyString());
    }

    // ========== CHECK STOCK TESTS ==========

    @Test
    @DisplayName("checkStock: returns correct quantity for existing item")
    void testCheckStock_returnsCorrectQuantity() {
        Inventory inv = new Inventory();
        inv.setItemName("Pen");
        inv.setQuantity(50);
        when(inventoryRepository.findByItemNameIgnoreCase("Pen")).thenReturn(Optional.of(inv));

        int stock = inventoryAgent.checkStock("Pen");

        assertEquals(50, stock);
        verify(auditAgent).logAction(eq("STOCK_CHECKED"), anyString(), contains("50"));
    }

    @Test
    @DisplayName("checkStock: returns 0 when item not found")
    void testCheckStock_returnsZeroWhenItemNotFound() {
        when(inventoryRepository.findByItemNameIgnoreCase(anyString())).thenReturn(Optional.empty());

        int stock = inventoryAgent.checkStock("Unknown Item");

        assertEquals(0, stock);
    }

    @Test
    @DisplayName("checkStock: case-insensitive lookup")
    void testCheckStock_caseInsensitive() {
        Inventory inv = new Inventory();
        inv.setItemName("Pen");
        inv.setQuantity(50);
        when(inventoryRepository.findByItemNameIgnoreCase("pen")).thenReturn(Optional.of(inv));

        int stock = inventoryAgent.checkStock("pen");

        assertEquals(50, stock);
    }

    // ========== DEDUCT STOCK TESTS ==========

    @Test
    @DisplayName("deductStock: reduces quantity on success")
    void testDeductStock_success_reducesQuantity() {
        Inventory inv = new Inventory();
        inv.setItemName("Pen");
        inv.setQuantity(100);
        when(inventoryRepository.findByItemNameIgnoreCase("Pen")).thenReturn(Optional.of(inv));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inv);

        boolean result = inventoryAgent.deductStock("Pen", 10);

        assertTrue(result);
        assertEquals(90, inv.getQuantity());
        verify(inventoryRepository).save(inv);
        verify(auditAgent).logAction(eq("STOCK_DEDUCTED"), anyString(), contains("deducted 10"));
    }

    @Test
    @DisplayName("deductStock: fails when insufficient stock")
    void testDeductStock_failsWhenInsufficientStock() {
        Inventory inv = new Inventory();
        inv.setItemName("Pen");
        inv.setQuantity(5);
        when(inventoryRepository.findByItemNameIgnoreCase("Pen")).thenReturn(Optional.of(inv));

        boolean result = inventoryAgent.deductStock("Pen", 10);

        assertFalse(result);
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("deductStock: fails when item not found")
    void testDeductStock_failsWhenItemNotFound() {
        when(inventoryRepository.findByItemNameIgnoreCase(anyString())).thenReturn(Optional.empty());

        boolean result = inventoryAgent.deductStock("NonExistent", 5);

        assertFalse(result);
    }

    @Test
    @DisplayName("deductStock: deducts exact remaining stock")
    void testDeductStock_exactAmount() {
        Inventory inv = new Inventory();
        inv.setItemName("Pen");
        inv.setQuantity(10);
        when(inventoryRepository.findByItemNameIgnoreCase("Pen")).thenReturn(Optional.of(inv));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inv);

        boolean result = inventoryAgent.deductStock("Pen", 10);

        assertTrue(result);
        assertEquals(0, inv.getQuantity());
    }

    // ========== UPDATE STOCK TESTS ==========

    @Test
    @DisplayName("updateStock: updates quantity for existing item")
    void testUpdateStock_success() {
        Inventory inv = new Inventory();
        inv.setItemName("Pen");
        inv.setQuantity(50);
        when(inventoryRepository.findByItemNameIgnoreCase("Pen")).thenReturn(Optional.of(inv));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inv);

        Inventory result = inventoryAgent.updateStock("Pen", 200);

        assertEquals(200, result.getQuantity());
        verify(inventoryRepository).save(inv);
        verify(auditAgent).logAction(eq("STOCK_UPDATED"), anyString(), contains("50 → 200"));
    }

    @Test
    @DisplayName("updateStock: throws when item not found")
    void testUpdateStock_itemNotFound() {
        when(inventoryRepository.findByItemNameIgnoreCase("Ghost")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> inventoryAgent.updateStock("Ghost", 100));
    }

    @Test
    @DisplayName("updateStock: throws when quantity is negative")
    void testUpdateStock_negativeQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryAgent.updateStock("Pen", -5));
    }

    @Test
    @DisplayName("updateStock: allows setting to zero")
    void testUpdateStock_setToZero() {
        Inventory inv = new Inventory();
        inv.setItemName("Pen");
        inv.setQuantity(50);
        when(inventoryRepository.findByItemNameIgnoreCase("Pen")).thenReturn(Optional.of(inv));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inv);

        Inventory result = inventoryAgent.updateStock("Pen", 0);

        assertEquals(0, result.getQuantity());
    }

    // ========== ADD ITEM TESTS ==========

    @Test
    @DisplayName("addItem: adds new item successfully")
    void testAddItem_success() {
        when(inventoryRepository.findByItemNameIgnoreCase("Stapler")).thenReturn(Optional.empty());
        when(inventoryRepository.save(any(Inventory.class))).thenAnswer(inv -> {
            Inventory i = inv.getArgument(0);
            i.setId(1L);
            return i;
        });

        Inventory result = inventoryAgent.addItem("Stapler", 25);

        assertEquals("Stapler", result.getItemName());
        assertEquals(25, result.getQuantity());
        verify(auditAgent).logAction(eq("ITEM_ADDED"), anyString(), contains("Stapler"));
    }

    @Test
    @DisplayName("addItem: throws when item already exists")
    void testAddItem_alreadyExists() {
        Inventory existing = new Inventory();
        existing.setItemName("Pen");
        when(inventoryRepository.findByItemNameIgnoreCase("Pen")).thenReturn(Optional.of(existing));

        assertThrows(RuntimeException.class,
                () -> inventoryAgent.addItem("Pen", 100));
    }

    @Test
    @DisplayName("addItem: throws when item name is blank")
    void testAddItem_blankName() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryAgent.addItem("", 10));
    }

    @Test
    @DisplayName("addItem: throws when item name is null")
    void testAddItem_nullName() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryAgent.addItem(null, 10));
    }

    @Test
    @DisplayName("addItem: throws when quantity is negative")
    void testAddItem_negativeQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryAgent.addItem("Stapler", -5));
    }

    // ========== GET ALL TESTS ==========

    @Test
    @DisplayName("getAllInventory: returns all items")
    void testGetAllInventory_returnsAllItems() {
        Inventory inv1 = new Inventory();
        inv1.setItemName("Pen");
        inv1.setQuantity(100);
        Inventory inv2 = new Inventory();
        inv2.setItemName("Notebooks");
        inv2.setQuantity(50);
        when(inventoryRepository.findAll()).thenReturn(List.of(inv1, inv2));

        List<Inventory> result = inventoryAgent.getAllInventory();

        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getAllInventory: returns empty list when no items")
    void testGetAllInventory_emptyList() {
        when(inventoryRepository.findAll()).thenReturn(List.of());

        List<Inventory> result = inventoryAgent.getAllInventory();

        assertTrue(result.isEmpty());
    }
}
