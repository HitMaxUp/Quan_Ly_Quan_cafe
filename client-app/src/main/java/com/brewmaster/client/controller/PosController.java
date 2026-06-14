package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.ClientSession;
import com.brewmaster.client.service.MenuClientService;
import com.brewmaster.client.service.OrderClientService;
import com.brewmaster.client.service.PaymentClientService;
import com.brewmaster.client.service.TableClientService;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.client.util.UiFormatters;
import com.brewmaster.client.viewmodel.CartItemViewModel;
import com.brewmaster.shared.dto.request.CreateOrderRequest;
import com.brewmaster.shared.dto.request.OrderItemRequest;
import com.brewmaster.shared.dto.request.PaymentRequest;
import com.brewmaster.shared.dto.response.CafeTableResponse;
import com.brewmaster.shared.dto.response.MenuItemResponse;
import com.brewmaster.shared.dto.response.OrderItemResponse;
import com.brewmaster.shared.dto.response.OrderResponse;
import com.brewmaster.shared.enums.MenuItemStatus;
import com.brewmaster.shared.enums.OrderType;
import com.brewmaster.shared.enums.PaymentMethod;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.enums.Role;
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
import java.util.List;

public class PosController {
    private final TableClientService tableClientService = new TableClientService();
    private final MenuClientService menuClientService = new MenuClientService();
    private final OrderClientService orderClientService = new OrderClientService();
    private final PaymentClientService paymentClientService = new PaymentClientService();
    private final ObservableList<CafeTableResponse> cafeTables = FXCollections.observableArrayList();
    private final ObservableList<MenuItemResponse> allMenuItems = FXCollections.observableArrayList();
    private final ObservableList<MenuItemResponse> menuItems = FXCollections.observableArrayList();
    private final ObservableList<OrderItemResponse> currentOrderItems = FXCollections.observableArrayList();
    private final ObservableList<CartItemViewModel> cartItems = FXCollections.observableArrayList();
    private OrderResponse currentOrder;

    @FXML
    private ComboBox<OrderType> orderTypeComboBox;

    @FXML
    private ComboBox<CafeTableResponse> tableComboBox;

    @FXML
    private ComboBox<PaymentMethod> paymentMethodComboBox;

    @FXML
    private TextField amountReceivedField;

    @FXML
    private TextField menuSearchField;

    @FXML
    private TableView<MenuItemResponse> menuTable;

    @FXML
    private TableColumn<MenuItemResponse, String> menuCodeColumn;

    @FXML
    private TableColumn<MenuItemResponse, String> menuNameColumn;

    @FXML
    private TableColumn<MenuItemResponse, String> menuCategoryColumn;

    @FXML
    private TableColumn<MenuItemResponse, BigDecimal> menuPriceColumn;

    @FXML
    private Label currentOrderLabel;

    @FXML
    private Label currentOrderCreatedAtLabel;

    @FXML
    private TableView<OrderItemResponse> currentOrderTable;

    @FXML
    private TableColumn<OrderItemResponse, String> currentOrderNameColumn;

    @FXML
    private TableColumn<OrderItemResponse, Integer> currentOrderQuantityColumn;

    @FXML
    private TableColumn<OrderItemResponse, BigDecimal> currentOrderPriceColumn;

    @FXML
    private TableColumn<OrderItemResponse, BigDecimal> currentOrderTotalColumn;

    @FXML
    private Label currentOrderTotalLabel;

    @FXML
    private TableView<CartItemViewModel> cartTable;

    @FXML
    private TableColumn<CartItemViewModel, String> cartNameColumn;

    @FXML
    private TableColumn<CartItemViewModel, Integer> cartQuantityColumn;

    @FXML
    private TableColumn<CartItemViewModel, BigDecimal> cartPriceColumn;

    @FXML
    private TableColumn<CartItemViewModel, BigDecimal> cartTotalColumn;

    @FXML
    private Label itemCountLabel;

    @FXML
    private Label orderTotalLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private Button saveOrderButton;

    @FXML
    private Button addItemButton;

    @FXML
    private Button removeItemButton;

    @FXML
    private Button dashboardNavButton;

    @FXML
    private Button paymentNavButton;

    @FXML
    private Button menuNavButton;

    @FXML
    private Button employeeNavButton;

    @FXML
    private Button csvNavButton;

    @FXML
    private void initialize() {
        applyRoleNavigation();

        menuCodeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        menuNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        menuCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        menuPriceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        UiFormatters.useMoneyFormat(menuPriceColumn);
        menuTable.setPlaceholder(new Label("Không có món phù hợp."));
        menuTable.setItems(menuItems);

        currentOrderNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        currentOrderQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        currentOrderPriceColumn.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        currentOrderTotalColumn.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        UiFormatters.useMoneyFormat(currentOrderPriceColumn);
        UiFormatters.useMoneyFormat(currentOrderTotalColumn);
        currentOrderTable.setPlaceholder(new Label("Chưa có món đã gọi."));
        currentOrderTable.setItems(currentOrderItems);

        cartNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        cartQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        cartPriceColumn.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        cartTotalColumn.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        UiFormatters.useMoneyFormat(cartPriceColumn);
        UiFormatters.useMoneyFormat(cartTotalColumn);
        cartTable.setPlaceholder(new Label("Chưa có món sắp thêm."));
        cartTable.setItems(cartItems);

        tableComboBox.setItems(cafeTables);
        orderTypeComboBox.setItems(FXCollections.observableArrayList(OrderType.values()));
        orderTypeComboBox.setValue(OrderType.TAKEAWAY);
        orderTypeComboBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(OrderType type) {
                if (type == null) {
                    return "";
                }
                return switch (type) {
                    case TAKEAWAY -> "Mang đi";
                    case DINE_IN_FREE_SEATING -> "Ngồi tự do";
                    case TABLE_SERVICE -> "Phục vụ tại bàn";
                };
            }

            @Override
            public OrderType fromString(String value) {
                return null;
            }
        });
        tableComboBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(CafeTableResponse table) {
                return table == null ? "" : table.getTableCode() + " - " + table.getTableName() + " (" + table.getCapacity() + ")";
            }

            @Override
            public CafeTableResponse fromString(String value) {
                return null;
            }
        });

        paymentMethodComboBox.setItems(FXCollections.observableArrayList(PaymentMethod.values()));
        paymentMethodComboBox.setValue(PaymentMethod.CASH);
        paymentMethodComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updatePaymentMethodState());
        orderTypeComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updateOrderTypeState());
        tableComboBox.valueProperty().addListener((observable, oldValue, newValue) -> loadCurrentOrderForSelectedTable());
        menuSearchField.textProperty().addListener((observable, oldValue, newValue) -> applyMenuFilter());
        cartItems.addListener((javafx.collections.ListChangeListener<CartItemViewModel>) change -> updateSummary());
        updateCurrentOrderSummary(null);
        updateOrderTypeState();
        updatePaymentMethodState();
        loadPosData();
    }

    @FXML
    private void handleAddItem() {
        MenuItemResponse selectedItem = menuTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showError("Vui lòng chọn món.");
            return;
        }
        cartItems.stream()
                .filter(item -> item.getMenuItemId() == selectedItem.getId())
                .findFirst()
                .ifPresentOrElse(CartItemViewModel::increaseQuantity, () -> cartItems.add(new CartItemViewModel(selectedItem, 1)));
        cartTable.refresh();
        updateSummary();
    }

    @FXML
    private void handleRemoveItem() {
        CartItemViewModel selectedItem = cartTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showError("Vui lòng chọn món trong giỏ.");
            return;
        }
        cartItems.remove(selectedItem);
        updateSummary();
    }

    @FXML
    private void handleClearCart() {
        cartItems.clear();
        updateSummary();
    }

    @FXML
    private void handleSearchMenu() {
        applyMenuFilter();
    }

    @FXML
    private void handleClearMenuSearch() {
        menuSearchField.clear();
        applyMenuFilter();
    }

    @FXML
    private void handleSaveOrder() {
        OrderType orderType = orderTypeComboBox.getValue() == null ? OrderType.TAKEAWAY : orderTypeComboBox.getValue();
        CafeTableResponse selectedTable = tableComboBox.getValue();
        if (orderType == OrderType.TABLE_SERVICE && selectedTable == null) {
            showError("Vui lòng chọn bàn cho đơn phục vụ tại bàn.");
            return;
        }
        if (cartItems.isEmpty()) {
            showError("Giỏ hàng đang trống.");
            return;
        }
        PaymentMethod paymentMethod = paymentMethodComboBox.getValue();
        if (paymentMethod == null) {
            showError("Vui lòng chọn phương thức thanh toán.");
            return;
        }
        BigDecimal amountReceived;
        try {
            amountReceived = paymentMethod == PaymentMethod.CARD ? BigDecimal.ZERO : parseCashAmount();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
            return;
        }

        List<OrderItemRequest> items = cartItems.stream()
                .map(item -> new OrderItemRequest(item.getMenuItemId(), item.getQuantity()))
                .toList();
        CreateOrderRequest request = new CreateOrderRequest(orderType, selectedTable == null ? null : selectedTable.getId(), items);

        setBusy(true);
        Task<OrderResponse> task = new Task<>() {
            @Override
            protected OrderResponse call() throws AuthClientException {
                OrderResponse order = orderClientService.createOrder(request);
                paymentClientService.process(new PaymentRequest(order.getId(), paymentMethod, amountReceived));
                return order;
            }
        };
        task.setOnSucceeded(event -> {
            OrderResponse order = task.getValue();
            currentOrder = order;
            currentOrderItems.setAll(order.getItems());
            updateCurrentOrderSummary(order);
            showSuccess("Đã thanh toán " + orderDisplayName(order) + " - Tổng: " + UiFormatters.money(order.getTotalAmount()));
            cartItems.clear();
            if (paymentMethodComboBox.getValue() == PaymentMethod.CASH) {
                amountReceivedField.clear();
            }
            setBusy(false);
            loadPosData();
        });
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    @FXML
    private void openPosScreen() {
        switchRoot("/fxml/pos.fxml", "Không thể mở màn hình POS.");
    }

    @FXML
    private void openMenuScreen() {
        if (!hasPermission(Permission.MENU_MANAGE)) {
            showError("Tài khoản hiện tại không có quyền quản lý thực đơn.");
            return;
        }
        switchRoot("/fxml/menu.fxml", "Không thể mở màn hình menu.");
    }

    @FXML
    private void openTableScreen() {
        if (!hasPermission(Permission.TABLE_MANAGE)) {
            showError("Tài khoản hiện tại không có quyền quản lý bàn.");
            return;
        }
        switchRoot("/fxml/tables.fxml", "Không thể mở màn hình bàn.");
    }

    @FXML
    private void openPaymentScreen() {
        if (!hasPermission(Permission.REPORT_VIEW) && !hasPermission(Permission.ORDER_CHECKOUT)) {
            showError("Tài khoản hiện tại không có quyền xem lịch sử bán hàng.");
            return;
        }
        switchRoot("/fxml/payment.fxml", "Không thể mở màn hình thanh toán.");
    }

    @FXML
    private void openDashboardScreen() {
        if (!hasPermission(Permission.DASHBOARD_VIEW)) {
            showError("Tài khoản hiện tại không có quyền xem tổng quan.");
            return;
        }
        switchRoot("/fxml/dashboard.fxml", "Không thể mở dashboard.");
    }

    @FXML
    private void openInventoryScreen() {
        if (!hasPermission(Permission.INVENTORY_MANAGE)) {
            showError("Tài khoản hiện tại không có quyền quản lý kho.");
            return;
        }
        switchRoot("/fxml/inventory.fxml", "Không thể mở màn hình kho.");
    }

    @FXML
    private void openEmployeeScreen() {
        if (!hasPermission(Permission.EMPLOYEE_MANAGE)) {
            showError("Tài khoản hiện tại không có quyền quản lý nhân viên.");
            return;
        }
        switchRoot("/fxml/employees.fxml", "Không thể mở màn hình nhân viên.");
    }

    @FXML
    private void openCsvScreen() {
        if (!hasPermission(Permission.CSV_IMPORT) && !hasPermission(Permission.CSV_EXPORT)) {
            showError("Tài khoản hiện tại không có quyền dùng CSV.");
            return;
        }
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

    private void loadPosData() {
        Long selectedTableId = tableComboBox.getValue() == null ? null : tableComboBox.getValue().getId();
        setBusy(true);
        Task<Void> task = new Task<>() {
            private List<CafeTableResponse> loadedTables;
            private List<MenuItemResponse> loadedMenu;

            @Override
            protected Void call() throws AuthClientException {
                loadedTables = tableClientService.listAll().stream()
                        .toList();
                loadedMenu = menuClientService.listAll().stream()
                        .filter(item -> item.getStatus() == MenuItemStatus.ACTIVE)
                        .toList();
                return null;
            }

            @Override
            protected void succeeded() {
                cafeTables.setAll(loadedTables);
                allMenuItems.setAll(loadedMenu);
                applyMenuFilter();

                if (!cafeTables.isEmpty()) {
                    CafeTableResponse tableToSelect = selectedTableId == null ? null : cafeTables.stream()
                            .filter(table -> table.getId() == selectedTableId)
                            .findFirst()
                            .orElse(null);
                    if (tableToSelect == null && orderTypeComboBox.getValue() == OrderType.TABLE_SERVICE) {
                        tableToSelect = cafeTables.get(0);
                    }
                    tableComboBox.setValue(tableToSelect);
                    loadCurrentOrderForSelectedTable();
                }
                showSuccess("Đã tải dữ liệu POS.");
                setBusy(false);
            }
        };
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
        startTask(task);
    }

    private void loadCurrentOrderForSelectedTable() {
        if (orderTypeComboBox.getValue() != OrderType.TABLE_SERVICE) {
            currentOrder = null;
            currentOrderItems.clear();
            updateCurrentOrderSummary(null);
            return;
        }
        CafeTableResponse selectedTable = tableComboBox.getValue();
        if (selectedTable == null) {
            currentOrder = null;
            currentOrderItems.clear();
            updateCurrentOrderSummary(null);
            return;
        }

        Task<OrderResponse> task = new Task<>() {
            @Override
            protected OrderResponse call() throws AuthClientException {
                return orderClientService.findOpenByTable(selectedTable.getId());
            }
        };
        task.setOnSucceeded(event -> {
            currentOrder = task.getValue();
            currentOrderItems.setAll(currentOrder == null ? List.of() : currentOrder.getItems());
            updateCurrentOrderSummary(currentOrder);
        });
        task.setOnFailed(event -> showError(errorMessage(task.getException())));
        startTask(task);
    }

    private void applyMenuFilter() {
        String keyword = menuSearchField.getText() == null ? "" : menuSearchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            menuItems.setAll(allMenuItems);
            return;
        }
        menuItems.setAll(allMenuItems.stream()
                .filter(item -> containsIgnoreCase(item.getCode(), keyword)
                        || containsIgnoreCase(item.getName(), keyword)
                        || containsIgnoreCase(item.getCategory(), keyword))
                .toList());
    }

    private void updateSummary() {
        int itemCount = cartItems.stream().mapToInt(CartItemViewModel::getQuantity).sum();
        BigDecimal total = cartItems.stream()
                .map(CartItemViewModel::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        itemCountLabel.setText(Integer.toString(itemCount));
        orderTotalLabel.setText(UiFormatters.money(total));
    }

    private void updateCurrentOrderSummary(OrderResponse order) {
        if (order == null) {
            currentOrderLabel.setText("Chưa có mã giao mở");
            currentOrderCreatedAtLabel.setText("");
            currentOrderTotalLabel.setText(UiFormatters.money(BigDecimal.ZERO));
            return;
        }
        currentOrderLabel.setText(orderDisplayName(order));
        currentOrderCreatedAtLabel.setText(UiFormatters.dateTime(order.getCreatedAt()));
        currentOrderTotalLabel.setText(UiFormatters.money(order.getTotalAmount()));
    }

    private void updateOrderTypeState() {
        boolean tableService = orderTypeComboBox.getValue() == OrderType.TABLE_SERVICE;
        tableComboBox.setDisable(!tableService);
        if (!tableService) {
            tableComboBox.getSelectionModel().clearSelection();
            currentOrder = null;
            currentOrderItems.clear();
            updateCurrentOrderSummary(null);
        } else if (tableComboBox.getValue() == null && !cafeTables.isEmpty()) {
            tableComboBox.setValue(cafeTables.get(0));
        }
    }

    private void updatePaymentMethodState() {
        boolean cardPayment = paymentMethodComboBox.getValue() == PaymentMethod.CARD;
        amountReceivedField.setDisable(cardPayment);
        amountReceivedField.setPromptText(cardPayment ? "Mô phỏng thẻ" : "Tiền khách đưa");
        if (cardPayment) {
            amountReceivedField.clear();
        }
    }

    private BigDecimal parseCashAmount() {
        String rawValue = amountReceivedField.getText();
        if (rawValue == null || rawValue.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập tiền khách đưa.");
        }
        try {
            return new BigDecimal(rawValue.trim().replace(",", ""));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Tiền khách đưa không hợp lệ.");
        }
    }

    private static String orderDisplayName(OrderResponse order) {
        if (order == null) {
            return "Chưa có đơn mở";
        }
        if (order.getPickupNumber() != null && !order.getPickupNumber().isBlank()) {
            return "Số nhận nước " + order.getPickupNumber();
        }
        return "Mã đơn " + UiFormatters.orderCode(order.getId());
    }

    private void setBusy(boolean busy) {
        saveOrderButton.setDisable(busy);
        addItemButton.setDisable(busy);
        removeItemButton.setDisable(busy);
        paymentMethodComboBox.setDisable(busy);
        amountReceivedField.setDisable(busy || paymentMethodComboBox.getValue() == PaymentMethod.CARD);
        orderTypeComboBox.setDisable(busy);
        tableComboBox.setDisable(busy || orderTypeComboBox.getValue() != OrderType.TABLE_SERVICE);
    }

    private void applyRoleNavigation() {
        if (ClientSession.getCurrentUser() != null && ClientSession.getCurrentUser().getRole() == Role.STAFF) {
            paymentNavButton.setText("Lịch sử ca");
        }
        setNavVisible(dashboardNavButton, hasPermission(Permission.DASHBOARD_VIEW));
        setNavVisible(paymentNavButton, hasPermission(Permission.REPORT_VIEW) || hasPermission(Permission.ORDER_CHECKOUT));
        setNavVisible(menuNavButton, hasPermission(Permission.MENU_MANAGE));
        setNavVisible(employeeNavButton, hasPermission(Permission.EMPLOYEE_MANAGE));
        setNavVisible(csvNavButton, hasPermission(Permission.CSV_IMPORT) || hasPermission(Permission.CSV_EXPORT));
    }

    private static void setNavVisible(Button button, boolean visible) {
        if (button == null) {
            return;
        }
        button.setVisible(visible);
        button.setManaged(visible);
    }

    private static boolean hasPermission(Permission permission) {
        return ClientSession.hasPermission(permission.name());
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

    private static String errorMessage(Throwable throwable) {
        return throwable == null || throwable.getMessage() == null ? "Thao tác thất bại." : throwable.getMessage();
    }

    private static boolean containsIgnoreCase(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword);
    }

    private static void startTask(Task<?> task) {
        Thread thread = new Thread(task, "pos-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
