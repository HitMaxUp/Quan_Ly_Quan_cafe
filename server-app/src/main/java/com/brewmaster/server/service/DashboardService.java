package com.brewmaster.server.service;

import com.brewmaster.server.config.DatabaseConfig;
import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.shared.dto.response.BestSellingItemResponse;
import com.brewmaster.shared.dto.response.DashboardSummaryResponse;
import com.brewmaster.shared.dto.response.IngredientResponse;
import com.brewmaster.shared.dto.response.RevenueTrendPointResponse;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DashboardService {
    private static final String SUMMARY_SQL = """
            SELECT
                COALESCE(SUM(CASE WHEN status = 'PAID' AND paid_at::date = CURRENT_DATE THEN total_amount ELSE 0 END), 0) AS revenue_today,
                COUNT(CASE WHEN status = 'PAID' AND paid_at::date = CURRENT_DATE THEN 1 END) AS orders_today,
                (
                    SELECT COALESCE(SUM(oi.quantity), 0)
                    FROM order_items oi
                    JOIN orders o ON o.id = oi.order_id
                    WHERE o.status = 'PAID'
                      AND o.paid_at::date = CURRENT_DATE
                ) AS active_tables
            FROM orders
            """;
    private static final String REVENUE_TREND_SQL = """
            SELECT paid_at::date AS business_date, COALESCE(SUM(total_amount), 0) AS revenue
            FROM orders
            WHERE status = 'PAID'
              AND paid_at::date >= CURRENT_DATE - INTERVAL '6 days'
            GROUP BY paid_at::date
            ORDER BY paid_at::date
            """;
    private static final String BEST_SELLING_SQL = """
            SELECT oi.item_name, SUM(oi.quantity) AS quantity_sold, COALESCE(SUM(oi.line_total), 0) AS revenue
            FROM order_items oi
            JOIN orders o ON o.id = oi.order_id
            WHERE o.status = 'PAID'
            GROUP BY oi.item_name
            ORDER BY quantity_sold DESC, revenue DESC, oi.item_name
            LIMIT 5
            """;

    private final DatabaseConfig databaseConfig;
    private final InventoryService inventoryService;

    public DashboardService(DatabaseConfig databaseConfig, InventoryService inventoryService) {
        this.databaseConfig = databaseConfig;
        this.inventoryService = inventoryService;
    }

    public DashboardSummaryResponse summary() {
        try (Connection connection = DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword()
        )) {
            DashboardSummaryMetrics metrics = loadMetrics(connection);
            List<IngredientResponse> lowStockAlerts = inventoryService.lowStock();
            return new DashboardSummaryResponse(
                    metrics.revenueToday(),
                    metrics.ordersToday(),
                    metrics.activeTables(),
                    lowStockAlerts,
                    loadRevenueTrend(connection),
                    loadBestSellingItems(connection)
            );
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load dashboard summary", exception);
        }
    }

    private static DashboardSummaryMetrics loadMetrics(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SUMMARY_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return new DashboardSummaryMetrics(BigDecimal.ZERO, 0, 0);
            }
            return new DashboardSummaryMetrics(
                    resultSet.getBigDecimal("revenue_today"),
                    resultSet.getInt("orders_today"),
                    resultSet.getInt("active_tables")
            );
        }
    }

    private static List<RevenueTrendPointResponse> loadRevenueTrend(Connection connection) throws SQLException {
        List<RevenueTrendPointResponse> trend = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(REVENUE_TREND_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                trend.add(new RevenueTrendPointResponse(
                        resultSet.getObject("business_date", LocalDate.class),
                        resultSet.getBigDecimal("revenue")
                ));
            }
        }
        return trend;
    }

    private static List<BestSellingItemResponse> loadBestSellingItems(Connection connection) throws SQLException {
        List<BestSellingItemResponse> items = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(BEST_SELLING_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                items.add(new BestSellingItemResponse(
                        resultSet.getString("item_name"),
                        resultSet.getInt("quantity_sold"),
                        resultSet.getBigDecimal("revenue")
                ));
            }
        }
        return items;
    }

    private record DashboardSummaryMetrics(BigDecimal revenueToday, int ordersToday, int activeTables) {
    }
}
