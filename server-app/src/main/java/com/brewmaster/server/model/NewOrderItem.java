package com.brewmaster.server.model;

public class NewOrderItem {
    private final long menuItemId;
    private final int quantity;

    public NewOrderItem(long menuItemId, int quantity) {
        this.menuItemId = menuItemId;
        this.quantity = quantity;
    }

    public long getMenuItemId() {
        return menuItemId;
    }

    public int getQuantity() {
        return quantity;
    }
}
