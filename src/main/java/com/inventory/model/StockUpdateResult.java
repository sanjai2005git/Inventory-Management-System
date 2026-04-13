package com.inventory.model;

public class StockUpdateResult {
    private final boolean success;
    private final String message;
    private final int previousQuantity;
    private final int newQuantity;
    private final InventoryItem item;

    private StockUpdateResult(boolean success, String message, int previousQuantity, int newQuantity, InventoryItem item) {
        this.success = success;
        this.message = message;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.item = item;
    }

    public static StockUpdateResult success(InventoryItem item, int previousQuantity) {
        return new StockUpdateResult(true, "Stock updated successfully", previousQuantity, item.getQuantity(), item);
    }

    public static StockUpdateResult failure(String message) {
        return new StockUpdateResult(false, message, 0, 0, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getPreviousQuantity() {
        return previousQuantity;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public InventoryItem getItem() {
        return item;
    }
}
