package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.CsvClientService;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.shared.dto.response.CsvResultResponse;
import com.brewmaster.shared.enums.CsvEntityType;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class CsvController {
    private final CsvClientService csvClientService = new CsvClientService();

    @FXML
    private ComboBox<CsvEntityType> entityTypeComboBox;

    @FXML
    private Button importButton;

    @FXML
    private Button exportButton;

    @FXML
    private TextArea resultArea;

    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        entityTypeComboBox.setItems(FXCollections.observableArrayList(CsvEntityType.MENU_ITEMS));
        entityTypeComboBox.setValue(CsvEntityType.MENU_ITEMS);
    }

    @FXML
    private void handleImport() {
        FileChooser fileChooser = csvFileChooser("Chọn file CSV để nhập");
        File selectedFile = fileChooser.showOpenDialog(importButton.getScene().getWindow());
        if (selectedFile == null) {
            return;
        }
        String csvContent;
        try {
            csvContent = Files.readString(selectedFile.toPath(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            showError("Không thể đọc file CSV.");
            return;
        }

        setBusy(true);
        Task<CsvResultResponse> task = new Task<>() {
            @Override
            protected CsvResultResponse call() throws AuthClientException {
                return csvClientService.importCsv(entityTypeComboBox.getValue(), csvContent);
            }
        };
        task.setOnSucceeded(event -> {
            CsvResultResponse result = task.getValue();
            resultArea.setText(formatResult(result));
            showSuccess("Nhập xong: " + result.getSuccessCount() + " thành công, " + result.getFailureCount() + " lỗi.");
            setBusy(false);
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void handleExport() {
        CsvEntityType entityType = entityTypeComboBox.getValue();
        if (entityType == null) {
            showError("Vui lòng chọn loại dữ liệu.");
            return;
        }

        setBusy(true);
        Task<CsvResultResponse> task = new Task<>() {
            @Override
            protected CsvResultResponse call() throws AuthClientException {
                return csvClientService.exportCsv(entityType);
            }
        };
        task.setOnSucceeded(event -> {
            CsvResultResponse result = task.getValue();
            FileChooser fileChooser = csvFileChooser("Lưu file CSV");
            fileChooser.setInitialFileName(entityType.name().toLowerCase() + ".csv");
            File targetFile = fileChooser.showSaveDialog(exportButton.getScene().getWindow());
            if (targetFile != null) {
                try {
                    Files.writeString(targetFile.toPath(), result.getCsvContent(), StandardCharsets.UTF_8);
                    resultArea.setText(formatResult(result));
                    showSuccess("Đã xuất " + result.getSuccessCount() + " dòng.");
                } catch (IOException exception) {
                    showError("Không thể ghi file CSV.");
                }
            }
            setBusy(false);
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void openCsvScreen() {
        switchRoot("/fxml/csv.fxml", "Không thể mở công cụ CSV.");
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
    private void openEmployeeScreen() {
        switchRoot("/fxml/employees.fxml", "Không thể mở màn hình nhân viên.");
    }

    @FXML
    private void openProfileScreen() {
        switchRoot("/fxml/profile.fxml", "Không thể mở màn hình cá nhân.");
    }

    @FXML
    private void handleLogout() {
        String errorMessage = LogoutSupport.logoutToLogin(resultArea);
        if (errorMessage != null) {
            showError(errorMessage);
        }
    }

    private static FileChooser csvFileChooser(String title) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File CSV", "*.csv"));
        return fileChooser;
    }

    private static String formatResult(CsvResultResponse result) {
        StringBuilder builder = new StringBuilder()
                .append("Loại dữ liệu: ").append(result.getEntityType()).append(System.lineSeparator())
                .append("Thành công: ").append(result.getSuccessCount()).append(System.lineSeparator())
                .append("Lỗi: ").append(result.getFailureCount()).append(System.lineSeparator());
        if (!result.getErrors().isEmpty()) {
            builder.append(System.lineSeparator()).append("Chi tiết lỗi:").append(System.lineSeparator());
            for (String error : result.getErrors()) {
                builder.append("- ").append(error).append(System.lineSeparator());
            }
        }
        return builder.toString();
    }

    private void setBusy(boolean busy) {
        importButton.setDisable(busy);
        exportButton.setDisable(busy);
        entityTypeComboBox.setDisable(busy);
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
            importButton.getScene().setRoot(root);
        } catch (IOException exception) {
            showError(errorMessage);
        }
    }

    private static String errorMessage(Throwable throwable) {
        return throwable == null || throwable.getMessage() == null ? "Thao tác thất bại." : throwable.getMessage();
    }

    private static void startTask(Task<?> task) {
        Thread thread = new Thread(task, "csv-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
