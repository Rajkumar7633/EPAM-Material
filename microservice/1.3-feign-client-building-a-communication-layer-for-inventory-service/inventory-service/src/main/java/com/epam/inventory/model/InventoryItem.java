package com.epam.inventory.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Represents an inventory record that tracks stock quantity for a product.
 * Each inventory item is linked to a ProductService product via {@code productId}.
 */
public class InventoryItem {

    private Long id;

    /** The ID of the product this inventory record tracks — must not be null. */
    @NotNull(message = "Product ID must not be null")
    private Long productId;

    /** Warehouse or shelf location — must not be blank. */
    @NotBlank(message = "Location must not be blank")
    private String location;

    /** Current stock quantity — must be zero or positive. */
    @Min(value = 0, message = "Quantity must be zero or greater")
    private int quantity;

    public InventoryItem() {
    }

    public InventoryItem(Long id, Long productId, String location, int quantity) {
        this.id = id;
        this.productId = productId;
        this.location = location;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
