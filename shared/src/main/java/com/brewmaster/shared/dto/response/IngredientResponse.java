package com.brewmaster.shared.dto.response;

import com.brewmaster.shared.enums.IngredientStatus;

import java.io.Serializable;
import java.math.BigDecimal;

public class IngredientResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;
    private final String ingredientCode;
    private final String name;
    private final String unit;
    private final BigDecimal quantityOnHand;
    private final BigDecimal lowStockThreshold;
    private final IngredientStatus status;
    private final boolean lowStock;

    public IngredientResponse(long id, String ingredientCode, String name, String unit, BigDecimal quantityOnHand,
                              BigDecimal lowStockThreshold, IngredientStatus status) {
        this.id = id;
        this.ingredientCode = ingredientCode;
        this.name = name;
        this.unit = unit;
        this.quantityOnHand = quantityOnHand;
        this.lowStockThreshold = lowStockThreshold;
        this.status = status;
        this.lowStock = status == IngredientStatus.ACTIVE && quantityOnHand.compareTo(lowStockThreshold) <= 0;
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

    public boolean isLowStock() {
        return lowStock;
    }
}
