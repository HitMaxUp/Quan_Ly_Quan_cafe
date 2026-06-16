package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.ClientSession;
import com.brewmaster.client.service.TableClientService;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.client.util.UiTableSupport;
import com.brewmaster.shared.dto.request.CafeTableRequest;
import com.brewmaster.shared.dto.response.CafeTableResponse;
import com.brewmaster.shared.enums.TableStatus;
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
import java.util.List;
import java.util.concurrent.Callable;

public class TableController {
    private final TableClientService tableClientService = new TableClientService();
    private final ObservableList<CafeTableResponse> tables = FXCollections.observableArrayList();

    @FXML
    private Label userLabel;

    @FXML
    private TableView<CafeTableResponse> tableView;

    @FXML
    private TableColumn<CafeTableResponse, String> codeColumn;

    @FXML
    private TableColumn<CafeTableResponse, String> tableNameColumn;

    @FXML
    private TableColumn<CafeTableResponse, Integer> capacityColumn;

    @FXML
    private TableColumn<CafeTableResponse, TableStatus> statusColumn;

    @FXML
    private TextField tableNameField;

    @FXML
    private TextField capacityField;

    @FXML
    private ComboBox<TableStatus> statusComboBox;

    @FXML
    private Button saveButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("tableCode"));
        tableNameColumn.setCellValueFactory(new PropertyValueFactory<>("tableName"));
        capacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        UiTableSupport.fitColumns(tableView);
        tableView.setItems(tables);

        statusComboBox.getItems().setAll(TableStatus.values());
        statusComboBox.setValue(TableStatus.AVAILABLE);

        if (ClientSession.getCurrentUser() != null) {
            userLabel.setText(ClientSession.getCurrentUser().getUsername() + " - " + ClientSession.getCurrentUser().getRole());
        }

        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selectedTable) -> populateForm(selectedTable));
        runListTask(() -> tableClientService.listAll(), "Đã tải danh sách bàn.");
    }

    @FXML
    private void handleRefresh() {
        runListTask(() -> tableClientService.listAll(), "Đã làm mới danh sách bàn.");
    }

    @FXML
    private void handleSave() {
        CafeTableResponse selectedTable = tableView.getSelectionModel().getSelectedItem();
        CafeTableRequest request;
        try {
            request = buildRequest(selectedTable == null ? null : selectedTable.getId());
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
            return;
        }

        setBusy(true);
        Task<CafeTableResponse> task = new Task<>() {
            @Override
            protected CafeTableResponse call() throws AuthClientException {
                return selectedTable == null ? tableClientService.create(request) : tableClientService.update(request);
            }
        };
        task.setOnSucceeded(event -> {
            showSuccess(selectedTable == null ? "Đã tạo bàn mới." : "Đã cập nhật bàn.");
            clearForm();
            setBusy(false);
            runListTask(() -> tableClientService.listAll(), "Đã tải lại danh sách bàn.");
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void handleDelete() {
        CafeTableResponse selectedTable = tableView.getSelectionModel().getSelectedItem();
        if (selectedTable == null) {
            showError("Vui lòng chọn bàn cần xóa.");
            return;
        }

        setBusy(true);
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws AuthClientException {
                tableClientService.delete(selectedTable.getId());
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            showSuccess("Đã xóa bàn.");
            clearForm();
            setBusy(false);
            runListTask(() -> tableClientService.listAll(), "Đã tải lại danh sách bàn.");
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    @FXML
    private void openTableScreen() {
        switchRoot("/fxml/tables.fxml", "Không thể mở màn hình bàn.");
    }

    @FXML
    private void openMenuScreen() {
        switchRoot("/fxml/menu.fxml", "Không thể mở màn hình menu.");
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
    private void openDashboardScreen() {
        switchRoot("/fxml/dashboard.fxml", "Không thể mở dashboard.");
    }

    @FXML
    private void openInventoryScreen() {
        switchRoot("/fxml/inventory.fxml", "Không thể mở màn hình kho.");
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
        String errorMessage = LogoutSupport.logoutToLogin(tableView);
        if (errorMessage != null) {
            showError(errorMessage);
        }
    }

    private void runListTask(Callable<List<CafeTableResponse>> callable, String successMessage) {
        setBusy(true);
        Task<List<CafeTableResponse>> task = new Task<>() {
            @Override
            protected List<CafeTableResponse> call() throws Exception {
                return callable.call();
            }
        };
        task.setOnSucceeded(event -> {
            tables.setAll(task.getValue());
            showSuccess(successMessage);
            setBusy(false);
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    private CafeTableRequest buildRequest(Long id) {
        String tableName = requiredText(tableNameField, "Tên bàn là bắt buộc.");
        int capacity;
        try {
            capacity = Integer.parseInt(requiredText(capacityField, "Sức chứa là bắt buộc."));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Sức chứa phải là số nguyên.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Sức chứa phải lớn hơn 0.");
        }
        TableStatus status = statusComboBox.getValue();
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái là bắt buộc.");
        }
        return new CafeTableRequest(id, tableName, capacity, status);
    }

    private void populateForm(CafeTableResponse cafeTable) {
        if (cafeTable == null) {
            return;
        }
        tableNameField.setText(cafeTable.getTableName());
        capacityField.setText(Integer.toString(cafeTable.getCapacity()));
        statusComboBox.setValue(cafeTable.getStatus());
    }

    private void clearForm() {
        tableView.getSelectionModel().clearSelection();
        tableNameField.clear();
        capacityField.clear();
        statusComboBox.setValue(TableStatus.AVAILABLE);
        messageLabel.setText("");
    }

    private void setBusy(boolean busy) {
        saveButton.setDisable(busy);
        deleteButton.setDisable(busy);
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
            tableView.getScene().setRoot(root);
        } catch (IOException exception) {
            showError(errorMessage);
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
        Thread thread = new Thread(task, "table-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
