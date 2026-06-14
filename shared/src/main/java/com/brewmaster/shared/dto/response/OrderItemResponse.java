package com.brewmaster.shared.dto.response;

import java.io.Serializable;
import java.math.BigDecimal;

public class OrderItemResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private long menuItemId;
    private String itemName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;

    public OrderItemResponse() {
    }

    public OrderItemResponse(long menuItemId, String itemName, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    public long getMenuItemId() {
        return menuItemId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}
