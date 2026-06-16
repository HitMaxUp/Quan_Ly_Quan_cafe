package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.InventoryClientService;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.client.util.UiFormatters;
import com.brewmaster.client.util.UiTableSupport;
import com.brewmaster.shared.dto.request.IngredientRequest;
import com.brewmaster.shared.dto.request.StockAdjustmentRequest;
import com.brewmaster.shared.dto.response.IngredientResponse;
import com.brewmaster.shared.dto.response.InventoryLogResponse;
import com.brewmaster.shared.enums.IngredientStatus;
import com.brewmaster.shared.enums.InventoryMovementType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class InventoryController {
    private final InventoryClientService inventoryClientService = new InventoryClientService();
    private final ObservableList<IngredientResponse> ingredients = FXCollections.observableArrayList();
    private final ObservableList<InventoryLogResponse> inventoryLogs = FXCollections.observableArrayList();

    @FXML
    private TableView<IngredientResponse> ingredientTable;

    @FXML
    private TableColumn<IngredientResponse, String> codeColumn;

    @FXML
    private TableColumn<IngredientResponse, String> nameColumn;

    @FXML
    private TableColumn<IngredientResponse, String> unitColumn;

    @FXML
    private TableColumn<IngredientResponse, BigDecimal> quantityColumn;

    @FXML
    private TableColumn<IngredientResponse, BigDecimal> thresholdColumn;

    @FXML
    private TableColumn<IngredientResponse, IngredientStatus> statusColumn;

    @FXML
    private TableColumn<IngredientResponse, Boolean> lowStockColumn;

    @FXML
    private TextField nameField;

    @FXML
    private TextField unitField;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField thresholdField;

    @FXML
    private ComboBox<IngredientStatus> statusComboBox;

    @FXML
    private TextField adjustmentQuantityField;

    @FXML
    private TextField reasonField;

    @FXML
    private TableView<InventoryLogResponse> logTable;

    @FXML
    private TableColumn<InventoryLogResponse, String> logIngredientColumn;

    @FXML
    private TableColumn<InventoryLogResponse, InventoryMovementType> logTypeColumn;

    @FXML
    private TableColumn<InventoryLogResponse, BigDecimal> logChangeColumn;

    @FXML
    private TableColumn<InventoryLogResponse, BigDecimal> logAfterColumn;

    @FXML
    private TableColumn<InventoryLogResponse, String> logReasonColumn;

    @FXML
    private TableColumn<InventoryLogResponse, LocalDateTime> logCreatedAtColumn;

    @FXML
    private Button saveButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button stockInButton;

    @FXML
    private Button stockOutButton;

    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("ingredientCode"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        unitColumn.setCellValueFactory(new PropertyValueFactory<>("unit"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantityOnHand"));
        thresholdColumn.setCellValueFactory(new PropertyValueFactory<>("lowStockThreshold"));
        UiFormatters.useNumberFormat(quantityColumn);
        UiFormatters.useNumberFormat(thresholdColumn);
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        lowStockColumn.setCellValueFactory(new PropertyValueFactory<>("lowStock"));
        UiTableSupport.fitColumns(ingredientTable);
        ingredientTable.setItems(ingredients);

        logIngredientColumn.setCellValueFactory(new PropertyValueFactory<>("ingredientName"));
        logTypeColumn.setCellValueFactory(new PropertyValueFactory<>("movementType"));
        logChangeColumn.setCellValueFactory(new PropertyValueFactory<>("quantityChange"));
        logAfterColumn.setCellValueFactory(new PropertyValueFactory<>("quantityAfter"));
        logReasonColumn.setCellValueFactory(new PropertyValueFactory<>("reason"));
        logCreatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        UiFormatters.useNumberFormat(logChangeColumn);
        UiFormatters.useNumberFormat(logAfterColumn);
        UiFormatters.useDateTimeFormat(logCreatedAtColumn);
        UiTableSupport.fitColumns(logTable);
        logTable.setItems(inventoryLogs);

        statusComboBox.getItems().setAll(IngredientStatus.values());
        statusComboBox.setValue(IngredientStatus.ACTIVE);
        ingredientTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selected) -> populateForm(selected));

        refreshAll("Đã tải dữ liệu kho.");
    }

    @FXML
    private void handleRefresh() {
        refreshAll("Đã làm mới dữ liệu kho.");
    }

    @FXML
    private void handleSave() {
        IngredientResponse selected = ingredientTable.getSelectionModel().getSelectedItem();
        IngredientRequest request;
        try {
            request = buildIngredientRequest(selected == null ? null : selected.getId());
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
            return;
        }

        setBusy(true);
        Task<IngredientResponse> task = new Task<>() {
            @Override
            protected IngredientResponse call() throws AuthClientException {
                return selected == null ? inventoryClientService.create(request) : inventoryClientService.update(request);
            }
        };
        task.setOnSucceeded(event -> {
            showSuccess(selected == null ? "Đã tạo nguyên liệu." : "Đã cập nhật nguyên liệu.");
            clearForm();
            setBusy(false);
            refreshAll("Đã tải lại dữ liệu kho.");
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void handleDelete() {
        IngredientResponse selected = ingredientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Vui lòng chọn nguyên liệu cần xóa.");
            return;
        }
        setBusy(true);
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws AuthClientException {
                inventoryClientService.delete(selected.getId());
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            showSuccess("Đã xóa nguyên liệu.");
            clearForm();
            setBusy(false);
            refreshAll("Đã tải lại dữ liệu kho.");
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void handleStockIn() {
        adjustStock(true);
    }

    @FXML
    private void handleStockOut() {
        adjustStock(false);
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    @FXML
    private void openInventoryScreen() {
        switchRoot("/fxml/inventory.fxml", "Không thể mở màn hình kho.");
    }

    @FXML
    private void openDashboardScreen() {
        switchRoot("/fxml/dashboard.fxml", "Không thể mở dashboard.");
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
        String errorMessage = LogoutSupport.logoutToLogin(ingredientTable);
        if (errorMessage != null) {
            showError(errorMessage);
        }
    }

    private void adjustStock(boolean stockIn) {
        IngredientResponse selected = ingredientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Vui lòng chọn nguyên liệu.");
            return;
        }
        StockAdjustmentRequest request;
        try {
            request = buildAdjustmentRequest(selected.getId());
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
            return;
        }
        setBusy(true);
        Task<IngredientResponse> task = new Task<>() {
            @Override
            protected IngredientResponse call() throws AuthClientException {
                return stockIn ? inventoryClientService.stockIn(request) : inventoryClientService.stockOut(request);
            }
        };
        task.setOnSucceeded(event -> {
            showSuccess(stockIn ? "Đã nhập kho." : "Đã xuất kho.");
            adjustmentQuantityField.clear();
            reasonField.clear();
            setBusy(false);
            refreshAll("Đã cập nhật tồn kho.");
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    private void refreshAll(String successMessage) {
        setBusy(true);
        Task<Void> task = new Task<>() {
            private List<IngredientResponse> loadedIngredients;
            private List<InventoryLogResponse> loadedLogs;

            @Override
            protected Void call() throws AuthClientException {
                loadedIngredients = inventoryClientService.listAll();
                loadedLogs = inventoryClientService.logs();
                return null;
            }

            @Override
            protected void succeeded() {
                ingredients.setAll(loadedIngredients);
                inventoryLogs.setAll(loadedLogs);
                showSuccess(successMessage);
                setBusy(false);
            }
        };
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    private IngredientRequest buildIngredientRequest(Long id) {
        String name = requiredText(nameField, "Tên nguyên liệu là bắt buộc.");
        String unit = requiredText(unitField, "Đơn vị là bắt buộc.");
        BigDecimal quantity = requiredDecimal(quantityField, "Số lượng tồn là bắt buộc.");
        BigDecimal threshold = requiredDecimal(thresholdField, "Ngưỡng cảnh báo là bắt buộc.");
        if (quantity.compareTo(BigDecimal.ZERO) < 0 || threshold.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Số lượng và ngưỡng cảnh báo không được âm.");
        }
        IngredientStatus status = statusComboBox.getValue();
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái là bắt buộc.");
        }
        return new IngredientRequest(id, name, unit, quantity, threshold, status);
    }

    private StockAdjustmentRequest buildAdjustmentRequest(long ingredientId) {
        BigDecimal quantity = requiredDecimal(adjustmentQuantityField, "Số lượng điều chỉnh là bắt buộc.");
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số lượng điều chỉnh phải lớn hơn 0.");
        }
        return new StockAdjustmentRequest(ingredientId, quantity, reasonField.getText());
    }

    private void populateForm(IngredientResponse ingredient) {
        if (ingredient == null) {
            return;
        }
        nameField.setText(ingredient.getName());
        unitField.setText(ingredient.getUnit());
        quantityField.setText(ingredient.getQuantityOnHand().toPlainString());
        thresholdField.setText(ingredient.getLowStockThreshold().toPlainString());
        statusComboBox.setValue(ingredient.getStatus());
    }

    private void clearForm() {
        ingredientTable.getSelectionModel().clearSelection();
        nameField.clear();
        unitField.clear();
        quantityField.clear();
        thresholdField.clear();
        statusComboBox.setValue(IngredientStatus.ACTIVE);
        adjustmentQuantityField.clear();
        reasonField.clear();
        messageLabel.setText("");
    }

    private void setBusy(boolean busy) {
        saveButton.setDisable(busy);
        deleteButton.setDisable(busy);
        stockInButton.setDisable(busy);
        stockOutButton.setDisable(busy);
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
            ingredientTable.getScene().setRoot(root);
        } catch (IOException exception) {
            showError(errorMessage);
        }
    }

    private static BigDecimal requiredDecimal(TextField field, String errorMessage) {
        try {
            return new BigDecimal(requiredText(field, errorMessage));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Giá trị số không hợp lệ.");
        }
    }

    private static String requiredText(TextField field, String errorMessage) {
        String value = field.getText();
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return value.trim();
    }

    private static String errorMessage(Throwable throwable) {
        return throwable == null || throwable.getMessage() == null ? "Thao tác thất bại." : throwable.getMessage();
    }

    private static void startTask(Task<?> task) {
        Thread thread = new Thread(task, "inventory-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
