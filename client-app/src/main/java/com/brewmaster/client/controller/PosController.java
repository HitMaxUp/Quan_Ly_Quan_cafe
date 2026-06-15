package com.brewmaster.client.controller;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.ClientSession;
import com.brewmaster.client.service.MenuClientService;
import com.brewmaster.client.service.OrderClientService;
import com.brewmaster.client.service.PaymentClientService;
import com.brewmaster.client.util.LogoutSupport;
import com.brewmaster.client.util.UiFormatters;
import com.brewmaster.client.viewmodel.CartItemViewModel;
import com.brewmaster.shared.dto.request.CreateOrderRequest;
import com.brewmaster.shared.dto.request.OrderItemRequest;
import com.brewmaster.shared.dto.request.PaymentRequest;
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
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PosController {
    private final MenuClientService menuClientService = new MenuClientService();
    private final OrderClientService orderClientService = new OrderClientService();
    private final PaymentClientService paymentClientService = new PaymentClientService();
    private final ObservableList<MenuItemResponse> allMenuItems = FXCollections.observableArrayList();
    private final ObservableList<MenuItemResponse> menuItems = FXCollections.observableArrayList();
    private final ObservableList<OrderResponse> pendingOrders = FXCollections.observableArrayList();
    private final ObservableList<CartItemViewModel> cartItems = FXCollections.observableArrayList();
    private OrderResponse currentOrder;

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
    private TableColumn<MenuItemResponse, Void> menuActionColumn;

    @FXML
    private TableView<OrderResponse> currentOrderTable;

    @FXML
    private TableColumn<OrderResponse, String> currentOrderCodeColumn;

    @FXML
    private TableColumn<OrderResponse, String> currentOrderItemsColumn;

    @FXML
    private TableColumn<OrderResponse, Integer> currentOrderQuantityColumn;

    @FXML
    private TableColumn<OrderResponse, BigDecimal> currentOrderTotalColumn;

    @FXML
    private TableColumn<OrderResponse, Void> currentOrderActionColumn;

    @FXML
    private TableView<CartItemViewModel> cartTable;

    @FXML
    private VBox cartEditorPanel;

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
    private Button confirmOrderButton;

    @FXML
    private VBox paymentReviewPanel;

    @FXML
    private VBox paymentReviewItemsBox;

    @FXML
    private Label paymentReviewTotalLabel;

    @FXML
    private TextField amountReceivedField;

    @FXML
    private TextField changeAmountField;

    @FXML
    private Button payButton;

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
        configureMenuActionColumn();
        menuTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        menuTable.setPlaceholder(new Label("Không có món phù hợp."));
        menuTable.setItems(menuItems);

        currentOrderCodeColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(UiFormatters.orderCode(data.getValue().getId())));
        currentOrderItemsColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(formatOrderItems(data.getValue())));
        currentOrderQuantityColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(totalQuantity(data.getValue())));
        currentOrderTotalColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        UiFormatters.useMoneyFormat(currentOrderTotalColumn);
        configureCurrentOrderActionColumn();
        alignCurrentOrderColumns();
        currentOrderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        bindPendingOrderColumnWidths();
        currentOrderTable.setPlaceholder(new Label("Chưa có đơn chờ món."));
        currentOrderTable.setItems(pendingOrders);
        configurePendingOrderDetailsDialog();

        cartNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        cartQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        cartPriceColumn.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        cartTotalColumn.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        UiFormatters.useMoneyFormat(cartPriceColumn);
        UiFormatters.useMoneyFormat(cartTotalColumn);
        configureCartQuantityColumn();
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        cartTable.setPlaceholder(new Label("Chưa có món sắp thêm."));
        cartTable.setItems(cartItems);

        menuSearchField.textProperty().addListener((observable, oldValue, newValue) -> applyMenuFilter());
        cartItems.addListener((javafx.collections.ListChangeListener<CartItemViewModel>) change -> {
            updateSummary();
            if (paymentReviewPanel.isVisible()) {
                renderPaymentReview();
                updateChangeAmount();
            }
        });
        amountReceivedField.textProperty().addListener((observable, oldValue, newValue) -> {
            String digitsOnly = newValue == null ? "" : newValue.replaceAll("[^0-9]", "");
            if (!digitsOnly.equals(newValue)) {
                amountReceivedField.setText(digitsOnly);
                return;
            }
            updateChangeAmount();
        });
        updateChangeAmount();
        loadPosData(true);
    }

    private void addMenuItemToCart(MenuItemResponse selectedItem) {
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
        hidePaymentReview();
        updateSummary();
    }

    private void completePendingOrder(OrderResponse order) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận hoàn thành");
        alert.setHeaderText("Hoàn thành " + orderDisplayName(order) + "?");
        alert.setContentText("Đơn sẽ biến mất khỏi danh sách chờ món.");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            pendingOrders.remove(order);
            if (currentOrder != null && currentOrder.getId() == order.getId()) {
                currentOrder = null;
            }
            showSuccess("Đã hoàn thành " + orderDisplayName(order) + ".");
        }
    }

    private void showPendingOrderDetails(OrderResponse order) {
        TableView<OrderItemResponse> detailTable = new TableView<>();
        detailTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        detailTable.setPrefHeight(260);

        TableColumn<OrderItemResponse, String> itemColumn = new TableColumn<>("Món");
        itemColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        itemColumn.setMinWidth(180);

        TableColumn<OrderItemResponse, Integer> quantityColumn = new TableColumn<>("SL");
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityColumn.setMinWidth(56);
        quantityColumn.setMaxWidth(70);

        TableColumn<OrderItemResponse, BigDecimal> priceColumn = new TableColumn<>("Đơn giá");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        priceColumn.setMinWidth(100);
        UiFormatters.useMoneyFormat(priceColumn);

        TableColumn<OrderItemResponse, BigDecimal> totalColumn = new TableColumn<>("Thành tiền");
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        totalColumn.setMinWidth(110);
        UiFormatters.useMoneyFormat(totalColumn);

        detailTable.getColumns().addAll(itemColumn, quantityColumn, priceColumn, totalColumn);
        detailTable.setItems(FXCollections.observableArrayList(order.getItems()));
        detailTable.getStyleClass().add("pos-fixed-table");

        Label totalLabel = new Label("Tổng đơn: " + UiFormatters.money(order.getTotalAmount()));
        totalLabel.getStyleClass().add("section-title");
        VBox content = new VBox(12, detailTable, totalLabel);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Chi tiết đơn chờ món");
        alert.setHeaderText(orderDisplayName(order));
        alert.getDialogPane().setContent(content);
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setPrefWidth(620);
        alert.showAndWait();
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
    private void handleConfirmOrder() {
        if (cartItems.isEmpty()) {
            showError("Giỏ hàng đang trống.");
            return;
        }
        amountReceivedField.clear();
        updateChangeAmount();
        renderPaymentReview();
        confirmOrderButton.setVisible(false);
        confirmOrderButton.setManaged(false);
        cartEditorPanel.setVisible(false);
        cartEditorPanel.setManaged(false);
        paymentReviewPanel.setVisible(true);
        paymentReviewPanel.setManaged(true);
        showSuccess("Vui lòng kiểm tra đơn và nhập tiền khách đưa.");
    }

    @FXML
    private void handleBackToCart() {
        hidePaymentReview();
        showSuccess("Đã quay lại giỏ hàng.");
    }

    @FXML
    private void handleAdd50k() {
        addCashThousands(50);
    }

    @FXML
    private void handleAdd100k() {
        addCashThousands(100);
    }

    @FXML
    private void handleAdd200k() {
        addCashThousands(200);
    }

    @FXML
    private void handleAdd500k() {
        addCashThousands(500);
    }

    @FXML
    private void handleNormalizeCashInput() {
        BigDecimal amountReceived = parseReceivedInputAmount();
        amountReceivedField.setText(amountReceived.toBigInteger().toString());
        amountReceivedField.positionCaret(amountReceivedField.getText().length());
        updateChangeAmount();
    }

    @FXML
    private void handlePayConfirmed() {
        if (cartItems.isEmpty()) {
            showError("Giỏ hàng đang trống.");
            hidePaymentReview();
            return;
        }
        BigDecimal amountReceived;
        try {
            amountReceived = parseReceivedAmount();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
            return;
        }

        List<OrderItemRequest> items = cartItems.stream()
                .map(item -> new OrderItemRequest(item.getMenuItemId(), item.getQuantity()))
                .toList();
        CreateOrderRequest request = new CreateOrderRequest(OrderType.TAKEAWAY, null, items);

        setBusy(true);
        Task<OrderResponse> task = new Task<>() {
            @Override
            protected OrderResponse call() throws AuthClientException {
                OrderResponse order = orderClientService.createOrder(request);
                paymentClientService.process(new PaymentRequest(order.getId(), PaymentMethod.CASH, amountReceived));
                return order;
            }
        };
        task.setOnSucceeded(event -> {
            OrderResponse order = task.getValue();
            currentOrder = order;
            pendingOrders.add(0, order);
            currentOrderTable.refresh();
            showSuccess("Thanh toán thành công " + orderDisplayName(order) + " - Tổng: " + UiFormatters.money(order.getTotalAmount()));
            cartItems.clear();
            hidePaymentReview();
            setBusy(false);
            loadPosData(false);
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

    private void loadPosData(boolean showLoadedMessage) {
        setBusy(true);
        Task<Void> task = new Task<>() {
            private List<MenuItemResponse> loadedMenu;

            @Override
            protected Void call() throws AuthClientException {
                loadedMenu = menuClientService.listAll().stream()
                        .filter(item -> item.getStatus() == MenuItemStatus.ACTIVE)
                        .toList();
                return null;
            }

            @Override
            protected void succeeded() {
                allMenuItems.setAll(loadedMenu);
                applyMenuFilter();
                if (showLoadedMessage) {
                    showSuccess("Đã tải dữ liệu POS.");
                }
                setBusy(false);
            }
        };
        task.setOnFailed(event -> {
            showError(errorMessage(task.getException()));
            setBusy(false);
        });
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
        BigDecimal total = cartTotal();
        itemCountLabel.setText(Integer.toString(itemCount));
        orderTotalLabel.setText(UiFormatters.money(total));
    }

    private void renderPaymentReview() {
        paymentReviewItemsBox.getChildren().clear();
        for (CartItemViewModel item : cartItems) {
            Label nameLabel = new Label(item.getName());
            nameLabel.setMaxWidth(Double.MAX_VALUE);
            nameLabel.getStyleClass().add("payment-review-item-name");

            Label quantityLabel = new Label("x" + item.getQuantity());
            quantityLabel.getStyleClass().add("payment-review-quantity");

            Label priceLabel = new Label(UiFormatters.money(item.getLineTotal()));
            priceLabel.getStyleClass().add("payment-review-price");

            Region spacer = new Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            HBox row = new HBox(10, nameLabel, spacer, quantityLabel, priceLabel);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("payment-review-item-row");
            paymentReviewItemsBox.getChildren().add(row);
        }
        paymentReviewTotalLabel.setText(UiFormatters.money(cartTotal()));
        updateChangeAmount();
    }

    private void hidePaymentReview() {
        paymentReviewPanel.setVisible(false);
        paymentReviewPanel.setManaged(false);
        cartEditorPanel.setVisible(true);
        cartEditorPanel.setManaged(true);
        confirmOrderButton.setVisible(true);
        confirmOrderButton.setManaged(true);
    }

    private BigDecimal cartTotal() {
        return cartItems.stream()
                .map(CartItemViewModel::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void addCashThousands(int thousands) {
        BigDecimal currentAmount = parseReceivedInputAmount();
        BigDecimal addedAmount = BigDecimal.valueOf(thousands).multiply(BigDecimal.valueOf(1000));
        amountReceivedField.setText(currentAmount.add(addedAmount).toBigInteger().toString());
    }

    private BigDecimal parseReceivedAmount() {
        BigDecimal amountReceived = parseReceivedInputAmount();
        if (amountReceived.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Vui lòng nhập tiền khách đưa.");
        }
        if (amountReceived.compareTo(cartTotal()) < 0) {
            throw new IllegalArgumentException("Tiền khách đưa phải lớn hơn hoặc bằng tổng tiền.");
        }
        return amountReceived;
    }

    private BigDecimal parseReceivedInputAmount() {
        String rawValue = amountReceivedField.getText();
        if (rawValue == null || rawValue.isBlank()) {
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal numericValue = new BigDecimal(rawValue);
            if (numericValue.compareTo(BigDecimal.valueOf(1000)) < 0) {
                return numericValue.multiply(BigDecimal.valueOf(1000));
            }
            return numericValue;
        } catch (NumberFormatException exception) {
            return BigDecimal.ZERO;
        }
    }

    private void updateChangeAmount() {
        BigDecimal amountReceived = parseReceivedInputAmount();
        BigDecimal changeAmount = amountReceived.subtract(cartTotal());
        if (changeAmount.compareTo(BigDecimal.ZERO) < 0) {
            changeAmount = BigDecimal.ZERO;
        }
        changeAmountField.setText(UiFormatters.money(changeAmount));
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
        confirmOrderButton.setDisable(busy);
        payButton.setDisable(busy);
        menuTable.setDisable(busy);
        removeItemButton.setDisable(busy);
        amountReceivedField.setDisable(busy);
    }

    private void applyRoleNavigation() {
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

    private static String formatOrderItems(OrderResponse order) {
        return order.getItems().stream()
                .map(item -> item.getQuantity() + "x " + item.getItemName())
                .collect(Collectors.joining(", "));
    }

    private static int totalQuantity(OrderResponse order) {
        return order.getItems().stream()
                .mapToInt(OrderItemResponse::getQuantity)
                .sum();
    }

    private void bindPendingOrderColumnWidths() {
        currentOrderItemsColumn.prefWidthProperty().bind(currentOrderTable.widthProperty().subtract(424));
    }

    private void alignCurrentOrderColumns() {
        currentOrderCodeColumn.setStyle("-fx-alignment: CENTER;");
        currentOrderItemsColumn.setStyle("-fx-alignment: CENTER;");
        currentOrderQuantityColumn.setStyle("-fx-alignment: CENTER;");
        currentOrderTotalColumn.setStyle("-fx-alignment: CENTER;");
        currentOrderActionColumn.setStyle("-fx-alignment: CENTER;");
    }

    private void configurePendingOrderDetailsDialog() {
        currentOrderTable.setOnMouseClicked(event -> {
            if (event.getButton() != MouseButton.PRIMARY || event.getClickCount() != 2) {
                return;
            }
            OrderResponse selectedOrder = currentOrderTable.getSelectionModel().getSelectedItem();
            if (selectedOrder != null) {
                showPendingOrderDetails(selectedOrder);
            }
        });
    }

    private void configureMenuActionColumn() {
        menuActionColumn.setCellFactory(column -> new TableCell<>() {
            private final Button addButton = new Button("Thêm");

            {
                addButton.getStyleClass().addAll("primary-button", "table-action-button");
                addButton.setMaxWidth(Double.MAX_VALUE);
                addButton.setOnAction(event -> {
                    if (getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                        return;
                    }
                    MenuItemResponse item = getTableView().getItems().get(getIndex());
                    addMenuItemToCart(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : addButton);
            }
        });
    }

    private void configureCurrentOrderActionColumn() {
        currentOrderActionColumn.setCellFactory(column -> new TableCell<>() {
            private final Button completeButton = new Button("Hoàn thành");

            {
                completeButton.getStyleClass().addAll("primary-button", "table-action-button");
                completeButton.setMaxWidth(Double.MAX_VALUE);
                completeButton.setOnAction(event -> {
                    if (getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                        return;
                    }
                    completePendingOrder(getTableView().getItems().get(getIndex()));
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : completeButton);
            }
        });
    }

    private void configureCartQuantityColumn() {
        cartQuantityColumn.setCellFactory(column -> new TableCell<>() {
            private final Button decreaseButton = new Button("-");
            private final Button increaseButton = new Button("+");
            private final Label quantityLabel = new Label();
            private final HBox controls = new HBox(6, decreaseButton, quantityLabel, increaseButton);

            {
                decreaseButton.getStyleClass().addAll("secondary-button", "quantity-button");
                increaseButton.getStyleClass().addAll("secondary-button", "quantity-button");
                quantityLabel.getStyleClass().add("quantity-label");
                controls.setAlignment(Pos.CENTER);
                decreaseButton.setOnAction(event -> {
                    if (getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                        return;
                    }
                    CartItemViewModel item = getTableView().getItems().get(getIndex());
                    if (item.getQuantity() <= 1) {
                        cartItems.remove(item);
                    } else {
                        item.decreaseQuantity();
                    }
                    cartTable.refresh();
                    updateSummary();
                });
                increaseButton.setOnAction(event -> {
                    if (getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                        return;
                    }
                    CartItemViewModel item = getTableView().getItems().get(getIndex());
                    item.increaseQuantity();
                    cartTable.refresh();
                    updateSummary();
                });
            }

            @Override
            protected void updateItem(Integer quantity, boolean empty) {
                super.updateItem(quantity, empty);
                if (empty || quantity == null) {
                    setGraphic(null);
                    return;
                }
                quantityLabel.setText(Integer.toString(quantity));
                setGraphic(controls);
            }
        });
    }

    private static void startTask(Task<?> task) {
        Thread thread = new Thread(task, "pos-client-task");
        thread.setDaemon(true);
        thread.start();
    }
}
