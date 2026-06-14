package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.ClientSession;
import com.brewmaster.client.service.PaymentClientService;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.client.util.UiFormatters;
import com.brewmaster.shared.dto.response.PaymentResponse;
import com.brewmaster.shared.enums.PaymentMethod;
import com.brewmaster.shared.enums.PaymentStatus;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.enums.Role;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentController {
    private final PaymentClientService paymentClientService = new PaymentClientService();
    private final ObservableList<PaymentResponse> paymentHistory = FXCollections.observableArrayList();

    @FXML
    private Label messageLabel;

    @FXML
    private Label pageTitleLabel;

    @FXML
    private Label screenSubtitleLabel;

    @FXML
    private Button refreshHistoryButton;

    @FXML
    private Button dashboardNavButton;

    @FXML
    private Button menuNavButton;

    @FXML
    private Button employeeNavButton;

    @FXML
    private Button csvNavButton;

    @FXML
    private TableView<PaymentResponse> historyTable;

    @FXML
    private TableColumn<PaymentResponse, String> paymentIdColumn;

    @FXML
    private TableColumn<PaymentResponse, String> orderIdColumn;

    @FXML
    private TableColumn<PaymentResponse, PaymentMethod> methodColumn;

    @FXML
    private TableColumn<PaymentResponse, PaymentStatus> statusColumn;

    @FXML
    private TableColumn<PaymentResponse, BigDecimal> amountColumn;

    @FXML
    private TableColumn<PaymentResponse, BigDecimal> changeColumn;

    @FXML
    private TableColumn<PaymentResponse, LocalDateTime> paidAtColumn;

    @FXML
    private void initialize() {
        applyRoleNavigation();
        paymentIdColumn.setCellValueFactory(new PropertyValueFactory<>("paymentCode"));
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("orderCode"));
        methodColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        changeColumn.setCellValueFactory(new PropertyValueFactory<>("changeAmount"));
        paidAtColumn.setCellValueFactory(new PropertyValueFactory<>("paidAt"));
        UiFormatters.useMoneyFormat(amountColumn);
        UiFormatters.useMoneyFormat(changeColumn);
        UiFormatters.useDateTimeFormat(paidAtColumn);
        historyTable.setItems(paymentHistory);

        loadHistory();
    }

    @FXML
    private void handleRefreshHistory() {
        loadHistory();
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
        String errorMessage = LogoutSupport.logoutToLogin(historyTable);
        if (errorMessage != null) {
            showError(errorMessage);
        }
    }

    private void loadHistory() {
        setBusy(true);
        Task<List<PaymentResponse>> task = new Task<>() {
            @Override
            protected List<PaymentResponse> call() throws AuthClientException {
                return paymentClientService.history();
            }
        };
        task.setOnSucceeded(event -> {
            paymentHistory.setAll(task.getValue());
            setBusy(false);
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    private void setBusy(boolean busy) {
        refreshHistoryButton.setDisable(busy);
    }

    private void applyRoleNavigation() {
        boolean staff = ClientSession.getCurrentUser() != null
                && ClientSession.getCurrentUser().getRole() == Role.STAFF;
        if (staff) {
            pageTitleLabel.setText("Lịch sử bán hàng trong ca");
            screenSubtitleLabel.setText("Ca làm việc");
        }
        setNavVisible(dashboardNavButton, ClientSession.hasPermission(Permission.DASHBOARD_VIEW.name()));
        setNavVisible(menuNavButton, ClientSession.hasPermission(Permission.MENU_MANAGE.name()));
        setNavVisible(employeeNavButton, ClientSession.hasPermission(Permission.EMPLOYEE_MANAGE.name()));
        setNavVisible(csvNavButton, ClientSession.hasPermission(Permission.CSV_IMPORT.name())
                || ClientSession.hasPermission(Permission.CSV_EXPORT.name()));
    }

    private static void setNavVisible(Button button, boolean visible) {
        if (button == null) {
            return;
        }
        button.setVisible(visible);
        button.setManaged(visible);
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
            historyTable.getScene().setRoot(root);
        } catch (IOException exception) {
            showError(errorMessage);
        }
    }

    private static String errorMessage(Throwable throwable) {
        return throwable == null || throwable.getMessage() == null ? "Thao tác thất bại." : throwable.getMessage();
    }

    private static void startTask(Task<?> task) {
        Thread thread = new Thread(task, "payment-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
