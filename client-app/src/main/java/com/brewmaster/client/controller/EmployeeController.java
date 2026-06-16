package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.EmployeeClientService;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.client.util.UiTableSupport;
import com.brewmaster.shared.dto.request.EmployeeRequest;
import com.brewmaster.shared.dto.response.EmployeeResponse;
import com.brewmaster.shared.enums.Role;
import com.brewmaster.shared.enums.UserStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.util.List;

public class EmployeeController {
    private final EmployeeClientService employeeClientService = new EmployeeClientService();
    private final ObservableList<EmployeeResponse> employees = FXCollections.observableArrayList();

    @FXML
    private TableView<EmployeeResponse> employeeTable;

    @FXML
    private TableColumn<EmployeeResponse, String> employeeCodeColumn;

    @FXML
    private TableColumn<EmployeeResponse, String> usernameColumn;

    @FXML
    private TableColumn<EmployeeResponse, String> fullNameColumn;

    @FXML
    private TableColumn<EmployeeResponse, String> phoneColumn;

    @FXML
    private TableColumn<EmployeeResponse, String> emailColumn;

    @FXML
    private TableColumn<EmployeeResponse, Role> roleColumn;

    @FXML
    private TableColumn<EmployeeResponse, UserStatus> statusColumn;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private ComboBox<Role> roleComboBox;

    @FXML
    private ComboBox<UserStatus> statusComboBox;

    @FXML
    private Button saveButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        employeeCodeColumn.setCellValueFactory(new PropertyValueFactory<>("employeeCode"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        UiTableSupport.fitColumns(employeeTable);
        employeeTable.setItems(employees);

        roleComboBox.setItems(FXCollections.observableArrayList(Role.ADMIN, Role.STAFF));
        roleComboBox.setValue(Role.STAFF);
        statusComboBox.setItems(FXCollections.observableArrayList(UserStatus.values()));
        statusComboBox.setValue(UserStatus.ACTIVE);

        employeeTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selected) -> populateForm(selected));
        loadEmployees("Đã tải danh sách nhân viên.");
    }

    @FXML
    private void handleRefresh() {
        loadEmployees("Đã làm mới danh sách nhân viên.");
    }

    @FXML
    private void handleSave() {
        EmployeeResponse selected = employeeTable.getSelectionModel().getSelectedItem();
        EmployeeRequest request;
        try {
            request = buildRequest(selected);
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
            return;
        }

        setBusy(true);
        Task<EmployeeResponse> task = new Task<>() {
            @Override
            protected EmployeeResponse call() throws AuthClientException {
                return selected == null ? employeeClientService.create(request) : employeeClientService.update(request);
            }
        };
        task.setOnSucceeded(event -> {
            showSuccess(selected == null ? "Đã tạo nhân viên." : "Đã cập nhật nhân viên.");
            clearForm();
            setBusy(false);
            loadEmployees("Đã tải lại danh sách nhân viên.");
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void handleDelete() {
        EmployeeResponse selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Vui lòng chọn nhân viên cần vô hiệu hóa.");
            return;
        }
        setBusy(true);
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws AuthClientException {
                employeeClientService.delete(selected.getEmployeeId());
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            showSuccess("Đã chuyển nhân viên sang INACTIVE.");
            clearForm();
            setBusy(false);
            loadEmployees("Đã tải lại danh sách nhân viên.");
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
    private void openEmployeeScreen() {
        switchRoot("/fxml/employees.fxml", "Không thể mở màn hình nhân viên.");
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
    private void openInventoryScreen() {
        switchRoot("/fxml/inventory.fxml", "Không thể mở màn hình kho.");
    }

    @FXML
    private void openCsvScreen() {
        switchRoot("/fxml/csv.fxml", "Không thể mở công cụ CSV.");
    }

    @FXML
    private void openProfileScreen() {
        switchRoot("/fxml/profile.fxml", "Không thể mở màn hình cá nhân.");
    }

    @FXML
    private void handleLogout() {
        String errorMessage = LogoutSupport.logoutToLogin(employeeTable);
        if (errorMessage != null) {
            showError(errorMessage);
        }
    }

    private void loadEmployees(String successMessage) {
        setBusy(true);
        Task<List<EmployeeResponse>> task = new Task<>() {
            @Override
            protected List<EmployeeResponse> call() throws AuthClientException {
                return employeeClientService.listAll();
            }
        };
        task.setOnSucceeded(event -> {
            employees.setAll(task.getValue());
            showSuccess(successMessage);
            setBusy(false);
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    private EmployeeRequest buildRequest(EmployeeResponse selected) {
        String username = requiredText(usernameField, "Tài khoản là bắt buộc.");
        String fullName = requiredText(fullNameField, "Tên nhân viên là bắt buộc.");
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        if (selected == null && password.isBlank()) {
            throw new IllegalArgumentException("Mật khẩu là bắt buộc khi tạo nhân viên.");
        }
        Role role = roleComboBox.getValue();
        if (role == null) {
            throw new IllegalArgumentException("Vai trò là bắt buộc.");
        }
        UserStatus status = statusComboBox.getValue();
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái là bắt buộc.");
        }
        return new EmployeeRequest(
                selected == null ? null : selected.getEmployeeId(),
                selected == null ? null : selected.getUserId(),
                username,
                password,
                fullName,
                phoneField.getText(),
                emailField.getText(),
                role,
                status
        );
    }

    private void populateForm(EmployeeResponse employee) {
        if (employee == null) {
            return;
        }
        usernameField.setText(employee.getUsername());
        passwordField.clear();
        fullNameField.setText(employee.getFullName());
        phoneField.setText(employee.getPhone() == null ? "" : employee.getPhone());
        emailField.setText(employee.getEmail() == null ? "" : employee.getEmail());
        roleComboBox.setValue(employee.getRole());
        statusComboBox.setValue(employee.getStatus());
    }

    private void clearForm() {
        employeeTable.getSelectionModel().clearSelection();
        usernameField.clear();
        passwordField.clear();
        fullNameField.clear();
        phoneField.clear();
        emailField.clear();
        roleComboBox.setValue(Role.STAFF);
        statusComboBox.setValue(UserStatus.ACTIVE);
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
            employeeTable.getScene().setRoot(root);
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
        Thread thread = new Thread(task, "employee-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
