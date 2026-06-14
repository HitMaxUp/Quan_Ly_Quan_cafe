package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.AuthClientService;
import com.brewmaster.client.service.ClientSession;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.shared.dto.response.LoginResponse;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.enums.Role;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

import java.io.IOException;

public class ProfileController {
    private final AuthClientService authClientService = new AuthClientService();

    @FXML
    private Label usernameLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Label scopeLabel;

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Button changePasswordButton;

    @FXML
    private Button dashboardNavButton;

    @FXML
    private Button posNavButton;

    @FXML
    private Button paymentNavButton;

    @FXML
    private Button menuNavButton;

    @FXML
    private Button employeeNavButton;

    @FXML
    private Button csvNavButton;

    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        LoginResponse currentUser = ClientSession.getCurrentUser();
        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            roleLabel.setText(currentUser.getRole() == Role.ADMIN ? "Admin - Quản lý cửa hàng" : "Nhân viên bán hàng");
            scopeLabel.setText(currentUser.getRole() == Role.ADMIN
                    ? "Quản lý tổng quan, thực đơn, nhân viên, hóa đơn và import/export."
                    : "Bán hàng POS, xem lịch sử bán hàng trong ca và đổi mật khẩu cá nhân.");
        }
        applyRoleNavigation();
    }

    @FXML
    private void handleChangePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        if (isBlank(currentPassword) || isBlank(newPassword) || isBlank(confirmPassword)) {
            showError("Vui lòng nhập đủ mật khẩu hiện tại, mật khẩu mới và xác nhận.");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            showError("Xác nhận mật khẩu mới không khớp.");
            return;
        }

        setBusy(true);
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws AuthClientException {
                authClientService.changePassword(currentPassword, newPassword);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            showSuccess("Đã đổi mật khẩu.");
            setBusy(false);
        });
        task.setOnFailed(event -> {
            showError(task.getException() == null ? "Đổi mật khẩu thất bại." : task.getException().getMessage());
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void openDashboardScreen() {
        switchRoot("/fxml/dashboard.fxml", "Không thể mở tổng quan.");
    }

    @FXML
    private void openPosScreen() {
        switchRoot("/fxml/pos.fxml", "Không thể mở POS.");
    }

    @FXML
    private void openPaymentScreen() {
        switchRoot("/fxml/payment.fxml", "Không thể mở hóa đơn.");
    }

    @FXML
    private void openMenuScreen() {
        switchRoot("/fxml/menu.fxml", "Không thể mở thực đơn.");
    }

    @FXML
    private void openEmployeeScreen() {
        switchRoot("/fxml/employees.fxml", "Không thể mở nhân viên.");
    }

    @FXML
    private void openCsvScreen() {
        switchRoot("/fxml/csv.fxml", "Không thể mở import/export.");
    }

    @FXML
    private void openProfileScreen() {
        switchRoot("/fxml/profile.fxml", "Không thể mở cá nhân.");
    }

    @FXML
    private void handleLogout() {
        String errorMessage = LogoutSupport.logoutToLogin(changePasswordButton);
        if (errorMessage != null) {
            showError(errorMessage);
        }
    }

    private void applyRoleNavigation() {
        boolean staff = ClientSession.getCurrentUser() != null
                && ClientSession.getCurrentUser().getRole() == Role.STAFF;
        if (staff) {
            paymentNavButton.setText("Lịch sử ca");
        }
        setNavVisible(dashboardNavButton, ClientSession.hasPermission(Permission.DASHBOARD_VIEW.name()));
        setNavVisible(posNavButton, staff);
        setNavVisible(paymentNavButton, ClientSession.hasPermission(Permission.REPORT_VIEW.name())
                || ClientSession.hasPermission(Permission.ORDER_CHECKOUT.name()));
        setNavVisible(menuNavButton, ClientSession.hasPermission(Permission.MENU_MANAGE.name()));
        setNavVisible(employeeNavButton, ClientSession.hasPermission(Permission.EMPLOYEE_MANAGE.name()));
        setNavVisible(csvNavButton, ClientSession.hasPermission(Permission.CSV_IMPORT.name())
                || ClientSession.hasPermission(Permission.CSV_EXPORT.name()));
    }

    private void setBusy(boolean busy) {
        changePasswordButton.setDisable(busy);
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
            changePasswordButton.getScene().setRoot(root);
        } catch (IOException exception) {
            showError(errorMessage);
        }
    }

    private static void setNavVisible(Button button, boolean visible) {
        button.setVisible(visible);
        button.setManaged(visible);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static void startTask(Task<?> task) {
        Thread thread = new Thread(task, "profile-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
