package com.brewmaster.shared.dto.response;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public class DashboardSummaryResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final BigDecimal revenueToday;
    private final int ordersToday;
    private final int activeTables;
    private final List<IngredientResponse> lowStockAlerts;
    private final List<RevenueTrendPointResponse> revenueTrend;
    private final List<BestSellingItemResponse> bestSellingItems;

    public DashboardSummaryResponse(BigDecimal revenueToday, int ordersToday, int activeTables,
                                    List<IngredientResponse> lowStockAlerts) {
        this(revenueToday, ordersToday, activeTables, lowStockAlerts, List.of(), List.of());
    }

    public DashboardSummaryResponse(BigDecimal revenueToday, int ordersToday, int activeTables,
                                    List<IngredientResponse> lowStockAlerts,
                                    List<RevenueTrendPointResponse> revenueTrend,
                                    List<BestSellingItemResponse> bestSellingItems) {
        this.revenueToday = revenueToday;
        this.ordersToday = ordersToday;
        this.activeTables = activeTables;
        this.lowStockAlerts = lowStockAlerts == null ? List.of() : List.copyOf(lowStockAlerts);
        this.revenueTrend = revenueTrend == null ? List.of() : List.copyOf(revenueTrend);
        this.bestSellingItems = bestSellingItems == null ? List.of() : List.copyOf(bestSellingItems);
    }

    public BigDecimal getRevenueToday() {
        return revenueToday;
    }

    public int getOrdersToday() {
        return ordersToday;
    }

    public int getActiveTables() {
        return activeTables;
    }

    public List<IngredientResponse> getLowStockAlerts() {
        return lowStockAlerts;
    }

    public List<RevenueTrendPointResponse> getRevenueTrend() {
        return revenueTrend;
    }

    public List<BestSellingItemResponse> getBestSellingItems() {
        return bestSellingItems;
    }
}
