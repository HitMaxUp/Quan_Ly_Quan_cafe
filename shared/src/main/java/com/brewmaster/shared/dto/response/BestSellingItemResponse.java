package com.brewmaster.shared.dto.response;

import java.io.Serializable;
import java.math.BigDecimal;

public class BestSellingItemResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String itemName;
    private final int quantitySold;
    private final BigDecimal revenue;

    public BestSellingItemResponse(String itemName, int quantitySold, BigDecimal revenue) {
        this.itemName = itemName;
        this.quantitySold = quantitySold;
        this.revenue = revenue;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }
}
