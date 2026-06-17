package com.myapp.model;

import java.util.List;

public class Order {
    private Long id;
    private Long userId;
    private Long productId;
    private int quantity;
    private String status;
    private List<Double> prices;

    public Order() {
    }

    /** Constructor for price-list based orders (used in parameterized tests). */
    public Order(List<Double> prices) {
        this.prices = prices;
    }

    public Order(Long id, Long userId, Long productId, int quantity, String status) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Double> getPrices() {
        return prices;
    }

    public void setPrices(List<Double> prices) {
        this.prices = prices;
    }
}

