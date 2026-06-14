package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.AuthClientService;
import com.brewmaster.client.service.ClientSession;
import com.brewmaster.shared.dto.response.LoginResponse;
import com.brewmaster.shared.enums.Permission;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {
    private final AuthClientService authClientService = new AuthClientService();

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        usernameField.setText("admin");
        messageLabel.setText("");
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (isBlank(username) || isBlank(password)) {
            showError("Vui lòng nhập tên đăng nhập và mật khẩu.");
            return;
        }

        setFormBusy(true);
        messageLabel.getStyleClass().removeAll("message-error", "message-success");
        messageLabel.setText("Đang kết nối server...");

        Task<LoginResponse> loginTask = new Task<>() {
            @Override
            protected LoginResponse call() throws AuthClientException {
                return authClientService.login(username.trim(), password);
            }
        };

        loginTask.setOnSucceeded(event -> {
            LoginResponse response = loginTask.getValue();
            ClientSession.setCurrentUser(response);
            if (response.getPermissions().contains(Permission.DASHBOARD_VIEW.name())) {
                openScreen("/fxml/dashboard.fxml", "Không thể mở dashboard.");
            } else {
                openScreen("/fxml/pos.fxml", "Không thể mở màn hình POS.");
            }
        });

        loginTask.setOnFailed(event -> {
            Throwable error = loginTask.getException();
            showError(error == null ? "Đăng nhập thất bại." : error.getMessage());
            setFormBusy(false);
        });

        Thread thread = new Thread(loginTask, "auth-login-task");
        thread.setDaemon(true);
        thread.start();
    }

    private void setFormBusy(boolean busy) {
        usernameField.setDisable(busy);
        passwordField.setDisable(busy);
        loginButton.setDisable(busy);
    }

    private void showError(String message) {
        messageLabel.getStyleClass().removeAll("message-success");
        messageLabel.getStyleClass().add("message-error");
        messageLabel.setText(message);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void openScreen(String fxmlPath, String errorMessage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            usernameField.getScene().setRoot(root);
        } catch (IOException exception) {
            showError(errorMessage);
            setFormBusy(false);
        }
    }
}
