package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.ClientSession;
import com.brewmaster.client.service.MenuClientService;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.client.util.UiFormatters;
import com.brewmaster.client.util.UiTableSupport;
import com.brewmaster.shared.dto.request.MenuItemRequest;
import com.brewmaster.shared.dto.response.MenuItemResponse;
import com.brewmaster.shared.enums.MenuItemStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;

public class MenuController {
    private static final String DEFAULT_CATEGORY = "Cà phê";
    private static final List<String> MENU_CATEGORIES = List.of(DEFAULT_CATEGORY, "Trà", "Trà Sữa");

    private final MenuClientService menuClientService = new MenuClientService();
    private final ObservableList<MenuItemResponse> allMenuItems = FXCollections.observableArrayList();
    private final ObservableList<MenuItemResponse> menuItems = FXCollections.observableArrayList();

    @FXML
    private Label userLabel;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<MenuItemResponse> menuTable;

    @FXML
    private TableColumn<MenuItemResponse, String> codeColumn;

    @FXML
    private TableColumn<MenuItemResponse, String> nameColumn;

    @FXML
    private TableColumn<MenuItemResponse, String> categoryColumn;

    @FXML
    private TableColumn<MenuItemResponse, BigDecimal> priceColumn;

    @FXML
    private TableColumn<MenuItemResponse, MenuItemStatus> statusColumn;

    @FXML
    private TableColumn<MenuItemResponse, Void> deleteActionColumn;

    @FXML
    private TextField codeField;

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private TextField priceField;

    @FXML
    private TextArea descriptionField;

    @FXML
    private ComboBox<MenuItemStatus> statusComboBox;

    @FXML
    private Button saveButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Label messageLabel;

    @FXML
    private void initialize() {
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        UiFormatters.useMoneyFormat(priceColumn);
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        configureDeleteActionColumn();
        UiTableSupport.fitColumns(menuTable);
        menuTable.setItems(menuItems);

        categoryComboBox.getItems().setAll(MENU_CATEGORIES);
        categoryComboBox.setValue(DEFAULT_CATEGORY);
        categoryComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updateGeneratedCodeForNewItem());
        statusComboBox.getItems().setAll(MenuItemStatus.values());
        statusComboBox.setValue(MenuItemStatus.ACTIVE);

        if (ClientSession.getCurrentUser() != null) {
            userLabel.setText(ClientSession.getCurrentUser().getUsername() + " - " + ClientSession.getCurrentUser().getRole());
        }

        menuTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selectedItem) -> populateForm(selectedItem));
        runListTask(() -> menuClientService.listAll(), "Đã tải danh sách menu.", true);
    }

    @FXML
    private void handleSearch() {
        runListTask(() -> menuClientService.search(searchField.getText()), "Đã tìm kiếm menu.", false);
    }

    @FXML
    private void handleRefresh() {
        searchField.clear();
        runListTask(() -> menuClientService.listAll(), "Đã làm mới danh sách menu.", true);
    }

    @FXML
    private void handleSave() {
        MenuItemResponse selectedItem = menuTable.getSelectionModel().getSelectedItem();
        MenuItemRequest request;
        try {
            request = buildRequest(selectedItem == null ? null : selectedItem.getId());
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
            return;
        }

        setBusy(true);
        Task<MenuItemResponse> task = new Task<>() {
            @Override
            protected MenuItemResponse call() throws AuthClientException {
                return selectedItem == null ? menuClientService.create(request) : menuClientService.update(request);
            }
        };
        task.setOnSucceeded(event -> {
            showSuccess(selectedItem == null ? "Đã tạo món mới." : "Đã cập nhật món.");
            clearForm();
            setBusy(false);
            runListTask(() -> menuClientService.listAll(), "Đã tải lại danh sách menu.", true);
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void handleDelete() {
        MenuItemResponse selectedItem = menuTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showError("Vui lòng chọn món cần xóa.");
            return;
        }
        deleteMenuItem(selectedItem);
    }

    private void deleteMenuItem(MenuItemResponse selectedItem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa món");
        alert.setHeaderText("Xóa món " + selectedItem.getName() + " khỏi danh sách?");
        alert.setContentText("Món sẽ không còn xuất hiện trong danh sách quản lý. ACTIVE/INACTIVE chỉ dùng để bật hoặc ẩn món ở POS nhân viên.");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        setBusy(true);
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws AuthClientException {
                menuClientService.delete(selectedItem.getId());
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            showSuccess("Đã xóa món khỏi danh sách.");
            menuItems.remove(selectedItem);
            clearForm();
            setBusy(false);
            runListTask(() -> menuClientService.listAll(), "Đã tải lại danh sách menu.", true);
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    private void configureDeleteActionColumn() {
        deleteActionColumn.setCellFactory(column -> new TableCell<>() {
            private final Button deleteRowButton = new Button("Xóa");

            {
                setAlignment(Pos.CENTER);
                deleteRowButton.getStyleClass().addAll("danger-button", "table-action-button");
                deleteRowButton.setMaxWidth(Double.MAX_VALUE);
                deleteRowButton.setOnAction(event -> {
                    if (getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                        return;
                    }
                    MenuItemResponse item = getTableView().getItems().get(getIndex());
                    menuTable.getSelectionModel().select(item);
                    deleteMenuItem(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteRowButton);
            }
        });
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    @FXML
    private void openMenuScreen() {
        switchRoot("/fxml/menu.fxml", "Không thể mở màn hình menu.");
    }

    @FXML
    private void openTableScreen() {
        switchRoot("/fxml/tables.fxml", "Không thể mở màn hình quản lý bàn.");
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
    private void openProfileScreen() {
        switchRoot("/fxml/profile.fxml", "Không thể mở màn hình cá nhân.");
    }

    @FXML
    private void handleLogout() {
        String errorMessage = LogoutSupport.logoutToLogin(menuTable);
        if (errorMessage != null) {
            showError(errorMessage);
        }
    }

    private void runListTask(Callable<List<MenuItemResponse>> callable, String successMessage, boolean updateCodeSource) {
        setBusy(true);
        Task<List<MenuItemResponse>> task = new Task<>() {
            @Override
            protected List<MenuItemResponse> call() throws Exception {
                return callable.call();
            }
        };
        task.setOnSucceeded(event -> {
            List<MenuItemResponse> loadedItems = task.getValue();
            if (updateCodeSource) {
                allMenuItems.setAll(loadedItems);
            }
            menuItems.setAll(loadedItems);
            updateGeneratedCodeForNewItem();
            showSuccess(successMessage);
            setBusy(false);
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    private MenuItemRequest buildRequest(Long id) {
        String name = requiredText(nameField, "Tên món là bắt buộc.");
        String category = requiredComboValue(categoryComboBox, "Nhóm món là bắt buộc.");
        String code = id == null ? generateMenuCode(category) : requiredText(codeField, "Mã món là bắt buộc.");
        codeField.setText(code);
        BigDecimal price;
        try {
            price = new BigDecimal(requiredText(priceField, "Giá là bắt buộc."));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Giá phải là số hợp lệ.");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá không được âm.");
        }
        MenuItemStatus status = statusComboBox.getValue();
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái là bắt buộc.");
        }
        return new MenuItemRequest(id, code, name, category, price, descriptionField.getText(), status);
    }

    private void populateForm(MenuItemResponse item) {
        if (item == null) {
            return;
        }
        codeField.setText(item.getCode());
        nameField.setText(item.getName());
        categoryComboBox.setValue(item.getCategory());
        priceField.setText(item.getPrice().toPlainString());
        descriptionField.setText(item.getDescription() == null ? "" : item.getDescription());
        statusComboBox.setValue(item.getStatus());
    }

    private void clearForm() {
        menuTable.getSelectionModel().clearSelection();
        nameField.clear();
        categoryComboBox.setValue(DEFAULT_CATEGORY);
        updateGeneratedCodeForNewItem();
        priceField.clear();
        descriptionField.clear();
        statusComboBox.setValue(MenuItemStatus.ACTIVE);
        messageLabel.setText("");
    }

    private void setBusy(boolean busy) {
        saveButton.setDisable(busy);
        deleteButton.setDisable(busy);
    }

    private void updateGeneratedCodeForNewItem() {
        if (menuTable.getSelectionModel().getSelectedItem() != null) {
            return;
        }
        String category = categoryComboBox.getValue();
        if (category == null || category.isBlank()) {
            codeField.clear();
            return;
        }
        codeField.setText(generateMenuCode(category));
    }

    private String generateMenuCode(String category) {
        String prefix = codePrefix(category);
        int nextNumber = allMenuItems.stream()
                .map(MenuItemResponse::getCode)
                .filter(code -> code != null && code.toUpperCase().startsWith(prefix))
                .map(code -> code.substring(prefix.length()))
                .filter(value -> value.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0) + 1;
        return prefix + String.format("%02d", nextNumber);
    }

    private static String codePrefix(String category) {
        return switch (category) {
            case "Cà phê" -> "CF";
            case "Trà Sữa" -> "MT";
            case "Trà" -> "TEA";
            default -> "MI";
        };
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
            menuTable.getScene().setRoot(root);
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

    private static String requiredComboValue(ComboBox<String> comboBox, String errorMessage) {
        String value = comboBox.getValue();
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return value.trim();
    }

    private static String errorMessage(Throwable throwable) {
        return throwable == null || throwable.getMessage() == null ? "Thao tác thất bại." : throwable.getMessage();
    }

    private static void startTask(Task<?> task) {
        Thread thread = new Thread(task, "menu-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
