package com.brewmaster.shared.dto.response;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RevenueTrendPointResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDate businessDate;
    private final BigDecimal revenue;

    public RevenueTrendPointResponse(LocalDate businessDate, BigDecimal revenue) {
        this.businessDate = businessDate;
        this.revenue = revenue;
    }

    public LocalDate getBusinessDate() {
        return businessDate;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }
}
