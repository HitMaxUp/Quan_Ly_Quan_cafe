package com.brewmaster.shared.dto.request;

import com.brewmaster.shared.enums.MenuItemStatus;

import java.io.Serializable;
import java.math.BigDecimal;

public class MenuItemRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String code;
    private String name;
    private String category;
    private BigDecimal price;
    private String description;
    private MenuItemStatus status;

    public MenuItemRequest() {
    }

    public MenuItemRequest(Long id, String code, String name, String category, BigDecimal price, String description, MenuItemStatus status) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.status = status;
    }

    public Long getId() {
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
