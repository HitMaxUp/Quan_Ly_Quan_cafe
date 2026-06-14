package com.brewmaster.server.model;

import com.brewmaster.shared.enums.IngredientStatus;

import java.math.BigDecimal;

public class Ingredient {
    private final long id;
    private final String ingredientCode;
    private final String name;
    private final String unit;
    private final BigDecimal quantityOnHand;
    private final BigDecimal lowStockThreshold;
    private final IngredientStatus status;

    public Ingredient(long id, String ingredientCode, String name, String unit, BigDecimal quantityOnHand,
                      BigDecimal lowStockThreshold, IngredientStatus status) {
        this.id = id;
        this.ingredientCode = ingredientCode;
        this.name = name;
        this.unit = unit;
        this.quantityOnHand = quantityOnHand;
        this.lowStockThreshold = lowStockThreshold;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getIngredientCode() {
        return ingredientCode;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public BigDecimal getQuantityOnHand() {
        return quantityOnHand;
    }

    public BigDecimal getLowStockThreshold() {
        return lowStockThreshold;
    }

    public IngredientStatus getStatus() {
        return status;
    }
}
