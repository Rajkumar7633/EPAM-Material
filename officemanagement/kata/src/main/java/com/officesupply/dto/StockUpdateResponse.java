package com.officesupply.dto;

public class StockUpdateResponse {
    private String itemName;
    private int previousQuantity;
    private int newQuantity;
    private String message;

    public StockUpdateResponse(String itemName, int previousQuantity, int newQuantity, String message) {
        this.itemName = itemName;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.message = message;
    }

    public String getItemName() { return itemName; }
    public int getPreviousQuantity() { return previousQuantity; }
    public int getNewQuantity() { return newQuantity; }
    public String getMessage() { return message; }
}
