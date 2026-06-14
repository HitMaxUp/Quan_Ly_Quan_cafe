package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.DashboardClientService;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.client.util.UiFormatters;
import com.brewmaster.shared.dto.response.BestSellingItemResponse;
import com.brewmaster.shared.dto.response.DashboardSummaryResponse;
import com.brewmaster.shared.dto.response.IngredientResponse;
import com.brewmaster.shared.dto.response.RevenueTrendPointResponse;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;

public class DashboardController {
    private static final DateTimeFormatter SHORT_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM");
    private static final DecimalFormat WHOLE_NUMBER_FORMATTER = new DecimalFormat("#,##0");

    private final DashboardClientService dashboardClientService = new DashboardClientService();
    private final ObservableList<IngredientResponse> lowStockAlerts = FXCollections.observableArrayList();
    private final ObservableList<BestSellingItemResponse> bestSellingItems = FXCollections.observableArrayList();

    @FXML
    private Label revenueTodayLabel;

    @FXML
    private Label ordersTodayLabel;

    @FXML
    private Label activeTablesLabel;

    @FXML
    private Label lowStockCountLabel;

    @FXML
    private LineChart<String, Number> revenueTrendChart;

    @FXML
    private CategoryAxis revenueDateAxis;

    @FXML
    private NumberAxis revenueAmountAxis;

    @FXML
    private TableView<BestSellingItemResponse> bestSellingTable;

    @FXML
    private TableColumn<BestSellingItemResponse, Number> bestSellingRankColumn;

    @FXML
    private TableColumn<BestSellingItemResponse, String> bestSellingItemColumn;

    @FXML
    private TableColumn<BestSellingItemResponse, Number> bestSellingQuantityColumn;

    @FXML
    private TableColumn<BestSellingItemResponse, BigDecimal> bestSellingRevenueColumn;

    @FXML
    private TableView<IngredientResponse> lowStockTable;

    @FXML
    private TableColumn<IngredientResponse, String> ingredientNameColumn;

    @FXML
    private TableColumn<IngredientResponse, String> unitColumn;

    @FXML
    private TableColumn<IngredientResponse, BigDecimal> quantityColumn;

    @FXML
    private TableColumn<IngredientResponse, BigDecimal> thresholdColumn;

    @FXML
    private Button refreshButton;

    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        ingredientNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        unitColumn.setCellValueFactory(new PropertyValueFactory<>("unit"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantityOnHand"));
        thresholdColumn.setCellValueFactory(new PropertyValueFactory<>("lowStockThreshold"));
        UiFormatters.useNumberFormat(quantityColumn);
        UiFormatters.useNumberFormat(thresholdColumn);
        lowStockTable.setItems(lowStockAlerts);
        bestSellingRankColumn.setCellValueFactory(cell ->
                new ReadOnlyIntegerWrapper(bestSellingTable.getItems().indexOf(cell.getValue()) + 1));
        bestSellingItemColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        bestSellingQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantitySold"));
        bestSellingRevenueColumn.setCellValueFactory(new PropertyValueFactory<>("revenue"));
        UiFormatters.useMoneyFormat(bestSellingRevenueColumn);
        bestSellingTable.setItems(bestSellingItems);
        bestSellingTable.setPlaceholder(new Label("Chưa có dữ liệu bán chạy."));
        configureCharts();
        loadDashboard();
    }

    @FXML
    private void handleRefresh() {
        loadDashboard();
    }

    @FXML
    private void openDashboardScreen() {
        switchRoot("/fxml/dashboard.fxml", "Không thể mở dashboard.");
    }

    @FXML
    private void openInventoryScreen() {
        switchRoot("/fxml/inventory.fxml", "Không thể mở màn hình kho.");
    }

    @FXML
    private void openPosScreen() {
        switchRoot("/fxml/pos.fxml", "Không thể mở màn hình POS.");
    }

    @FXML
    private void openPaymentScreen() {
        switchRoot("/fxml/payment.fxml", "Không thể mở màn hình thanh toán.");
    }

    @FXML
    private void openMenuScreen() {
        switchRoot("/fxml/menu.fxml", "Không thể mở màn hình menu.");
    }

    @FXML
    private void openTableScreen() {
        switchRoot("/fxml/tables.fxml", "Không thể mở màn hình bàn.");
    }

    @FXML
    private void openEmployeeScreen() {
        switchRoot("/fxml/employees.fxml", "Không thể mở màn hình nhân viên.");
    }

    @FXML
    private void openCsvScreen() {
        switchRoot("/fxml/csv.fxml", "Không thể mở công cụ CSV.");
    }

    @FXML
    private void handleLogout() {
        String errorMessage = LogoutSupport.logoutToLogin(lowStockTable);
        if (errorMessage != null) {
            showError(errorMessage);
        }
    }

    private void loadDashboard() {
        setBusy(true);
        Task<DashboardSummaryResponse> task = new Task<>() {
            @Override
            protected DashboardSummaryResponse call() throws AuthClientException {
                return dashboardClientService.summary();
            }
        };
        task.setOnSucceeded(event -> {
            DashboardSummaryResponse summary = task.getValue();
            revenueTodayLabel.setText(UiFormatters.money(summary.getRevenueToday()));
            ordersTodayLabel.setText(Integer.toString(summary.getOrdersToday()));
            activeTablesLabel.setText(Integer.toString(summary.getActiveTables()));
            lowStockAlerts.setAll(summary.getLowStockAlerts());
            lowStockCountLabel.setText(Integer.toString(summary.getLowStockAlerts().size()));
            updateRevenueTrend(summary);
            bestSellingItems.setAll(summary.getBestSellingItems());
            showSuccess("Dashboard đã cập nhật.");
            setBusy(false);
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    private void updateRevenueTrend(DashboardSummaryResponse summary) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Doanh thu");
        for (RevenueTrendPointResponse point : summary.getRevenueTrend()) {
            series.getData().add(new XYChart.Data<>(
                    point.getBusinessDate().format(SHORT_DATE_FORMATTER),
                    point.getRevenue()
            ));
        }
        revenueTrendChart.getData().setAll(series);
        revenueTrendChart.setLegendVisible(false);
    }

    private void configureCharts() {
        revenueTrendChart.setLegendVisible(false);
        revenueTrendChart.setAlternativeColumnFillVisible(false);
        revenueTrendChart.setAlternativeRowFillVisible(false);
        revenueTrendChart.setHorizontalZeroLineVisible(false);
        revenueDateAxis.setTickLabelRotation(0);
        revenueDateAxis.setTickLabelGap(8);
        revenueAmountAxis.setMinorTickVisible(false);
        revenueAmountAxis.setTickLabelFormatter(new NumberAxis.DefaultFormatter(revenueAmountAxis) {
            @Override
            public String toString(Number value) {
                double amount = value.doubleValue();
                if (amount >= 1_000_000) {
                    return WHOLE_NUMBER_FORMATTER.format(amount / 1_000_000) + "M";
                }
                if (amount >= 1_000) {
                    return WHOLE_NUMBER_FORMATTER.format(amount / 1_000) + "K";
                }
                return WHOLE_NUMBER_FORMATTER.format(amount);
            }
        });
    }

    private void setBusy(boolean busy) {
        refreshButton.setDisable(busy);
    }

    private void showError(String message) {
        messageLabel.getStyleClass().removeAll("message-success");
        messageLabel.getStyleClass().add("message-error");
        messageLabel.setText(message);
    }

    private void showSuccess(String message) {
        messageLabel.getStyleClass().removeAll("message-error");
        messageLabel.getStyleClass().add("message-success");
        messageLabel.setText(message);
    }

    private void switchRoot(String fxmlPath, String errorMessage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            lowStockTable.getScene().setRoot(root);
        } catch (IOException exception) {
            showError(errorMessage);
        }
    }

    private static String errorMessage(Throwable throwable) {
        return throwable == null || throwable.getMessage() == null ? "Thao tác thất bại." : throwable.getMessage();
    }

    private static void startTask(Task<?> task) {
        Thread thread = new Thread(task, "dashboard-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
