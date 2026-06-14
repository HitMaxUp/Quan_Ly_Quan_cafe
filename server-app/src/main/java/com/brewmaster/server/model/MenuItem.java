package com.brewmaster.server.model;

import com.brewmaster.shared.enums.MenuItemStatus;

import java.math.BigDecimal;

public class MenuItem {
    private final long id;
    private final String code;
    private final String name;
    private final String category;
    private final BigDecimal price;
    private final String description;
    private final MenuItemStatus status;

    public MenuItem(long id, String code, String name, String category, BigDecimal price, String description, MenuItemStatus status) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public MenuItemStatus getStatus() {
        return status;
    }
}
