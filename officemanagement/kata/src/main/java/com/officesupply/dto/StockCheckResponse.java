package com.officesupply.dto;

public class StockCheckResponse {
    private String itemName;
    private int available;

    public StockCheckResponse(String itemName, int available) {
        this.itemName = itemName;
        this.available = available;
    }

    public String getItemName() { return itemName; }
    public int getAvailable() { return available; }
}
