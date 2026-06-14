package com.brewmaster.shared.dto.request;

import java.io.Serializable;

public class OrderItemRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private long menuItemId;
    private int quantity;

    public OrderItemRequest() {
    }

    public OrderItemRequest(long menuItemId, int quantity) {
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
