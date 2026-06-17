package com.epam.inventory.model;

import com.epam.inventory.dto.ProductResponse;

/**
 * Enriched view of an inventory item that includes full product details
 * fetched from ProductService via Feign Client.
 *
 * <p>Returned by {@code GET /inventory/{id}/product} to give callers both
 * the inventory record (id, location, quantity) and the associated product
 * details (name, description, price) in a single response.
 */
public class InventoryItemWithProduct {

    private Long id;
    private String location;
    private int quantity;
    private ProductResponse product;

    public InventoryItemWithProduct() {
    }

    public InventoryItemWithProduct(Long id, String location, int quantity, ProductResponse product) {
        this.id = id;
        this.location = location;
        this.quantity = quantity;
        this.product = product;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public ProductResponse getProduct() {
        return product;
    }

    public void setProduct(ProductResponse product) {
        this.product = product;
    }
}
