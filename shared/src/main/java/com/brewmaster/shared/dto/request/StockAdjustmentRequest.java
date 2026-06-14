package com.brewmaster.shared.dto.request;

import java.io.Serializable;
import java.math.BigDecimal;

public class StockAdjustmentRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private long ingredientId;
    private BigDecimal quantity;
    private String reason;

    public StockAdjustmentRequest() {
    }

    public StockAdjustmentRequest(long ingredientId, BigDecimal quantity, String reason) {
        this.ingredientId = ingredientId;
        this.quantity = quantity;
        this.reason = reason;
    }

    public long getIngredientId() {
        return ingredientId;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }
}
