package com.brewmaster.shared.dto.response;

import com.brewmaster.shared.enums.InventoryMovementType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class InventoryLogResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;
    private final long ingredientId;
    private final String ingredientName;
    private final InventoryMovementType movementType;
    private final BigDecimal quantityChange;
    private final BigDecimal quantityAfter;
    private final String reason;
    private final LocalDateTime createdAt;

    public InventoryLogResponse(long id, long ingredientId, String ingredientName, InventoryMovementType movementType,
                                BigDecimal quantityChange, BigDecimal quantityAfter, String reason, LocalDateTime createdAt) {
        this.id = id;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.movementType = movementType;
        this.quantityChange = quantityChange;
        this.quantityAfter = quantityAfter;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public long getIngredientId() {
        return ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public InventoryMovementType getMovementType() {
        return movementType;
    }

    public BigDecimal getQuantityChange() {
        return quantityChange;
    }

    public BigDecimal getQuantityAfter() {
        return quantityAfter;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
