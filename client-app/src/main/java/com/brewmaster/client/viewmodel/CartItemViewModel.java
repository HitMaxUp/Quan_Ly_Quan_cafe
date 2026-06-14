package com.brewmaster.client.viewmodel;

import com.brewmaster.shared.dto.response.MenuItemResponse;

import java.math.BigDecimal;

public class CartItemViewModel {
    private final MenuItemResponse menuItem;
    private int quantity;

    public CartItemViewModel(MenuItemResponse menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    public long getMenuItemId() {
        return menuItem.getId();
    }

    public String getName() {
        return menuItem.getName();
    }

    public BigDecimal getUnitPrice() {
        return menuItem.getPrice();
    }

    public int getQuantity() {
        return quantity;
    }

    public void increaseQuantity() {
        quantity++;
    }

    public void decreaseQuantity() {
        if (quantity > 1) {
            quantity--;
        }
    }

    public BigDecimal getLineTotal() {
        return menuItem.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
