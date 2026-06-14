package com.brewmaster.shared.dto.request;

import com.brewmaster.shared.enums.IngredientStatus;

import java.io.Serializable;
import java.math.BigDecimal;

public class IngredientRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String unit;
    private BigDecimal quantityOnHand;
    private BigDecimal lowStockThreshold;
    private IngredientStatus status;

    public IngredientRequest() {
    }

    public IngredientRequest(Long id, String name, String unit, BigDecimal quantityOnHand,
                             BigDecimal lowStockThreshold, IngredientStatus status) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.quantityOnHand = quantityOnHand;
        this.lowStockThreshold = lowStockThreshold;
        this.status = status;
    }

    public Long getId() {
        return id;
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
