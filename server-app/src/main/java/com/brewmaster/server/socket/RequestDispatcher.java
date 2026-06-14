package com.brewmaster.server.socket;

import com.brewmaster.server.socket.handler.DashboardHandler;
import com.brewmaster.server.socket.handler.CsvHandler;
import com.brewmaster.server.socket.handler.EmployeeHandler;
import com.brewmaster.server.socket.handler.InventoryHandler;
import com.brewmaster.server.socket.handler.LoginHandler;
import com.brewmaster.server.socket.handler.LogoutHandler;
import com.brewmaster.server.socket.handler.MenuHandler;
import com.brewmaster.server.socket.handler.OrderHandler;
import com.brewmaster.server.socket.handler.PaymentHandler;
import com.brewmaster.server.socket.handler.PingHandler;
import com.brewmaster.server.socket.handler.TableHandler;
import com.brewmaster.shared.dto.request.ChangePasswordRequest;
import com.brewmaster.shared.dto.request.LoginRequest;
import com.brewmaster.shared.dto.request.PingRequest;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class RequestDispatcher {
    private final LoginHandler loginHandler;
    private final LogoutHandler logoutHandler;
    private final PingHandler pingHandler;
    private final MenuHandler menuHandler;
    private final TableHandler tableHandler;
    private final OrderHandler orderHandler;
    private final PaymentHandler paymentHandler;
    private final InventoryHandler inventoryHandler;
    private final DashboardHandler dashboardHandler;
    private final EmployeeHandler employeeHandler;
    private final CsvHandler csvHandler;

    public RequestDispatcher(LoginHandler loginHandler, PingHandler pingHandler) {
        this(loginHandler, null, pingHandler);
    }

    public RequestDispatcher(LoginHandler loginHandler, LogoutHandler logoutHandler, PingHandler pingHandler) {
        this(loginHandler, logoutHandler, pingHandler, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, PingHandler pingHandler, MenuHandler menuHandler) {
        this(loginHandler, null, pingHandler, menuHandler);
    }

    public RequestDispatcher(LoginHandler loginHandler, LogoutHandler logoutHandler, PingHandler pingHandler, MenuHandler menuHandler) {
        this(loginHandler, logoutHandler, pingHandler, menuHandler, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, PingHandler pingHandler, MenuHandler menuHandler, TableHandler tableHandler) {
        this(loginHandler, null, pingHandler, menuHandler, tableHandler);
    }

    public RequestDispatcher(LoginHandler loginHandler, LogoutHandler logoutHandler, PingHandler pingHandler,
                             MenuHandler menuHandler, TableHandler tableHandler) {
        this(loginHandler, logoutHandler, pingHandler, menuHandler, tableHandler, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, PingHandler pingHandler, MenuHandler menuHandler,
                             TableHandler tableHandler, OrderHandler orderHandler) {
        this(loginHandler, null, pingHandler, menuHandler, tableHandler, orderHandler);
    }

    public RequestDispatcher(LoginHandler loginHandler, LogoutHandler logoutHandler, PingHandler pingHandler,
                             MenuHandler menuHandler, TableHandler tableHandler, OrderHandler orderHandler) {
        this(loginHandler, logoutHandler, pingHandler, menuHandler, tableHandler, orderHandler, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, PingHandler pingHandler, MenuHandler menuHandler,
                             TableHandler tableHandler, OrderHandler orderHandler, PaymentHandler paymentHandler) {
        this(loginHandler, null, pingHandler, menuHandler, tableHandler, orderHandler, paymentHandler, null, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, LogoutHandler logoutHandler, PingHandler pingHandler,
                             MenuHandler menuHandler, TableHandler tableHandler, OrderHandler orderHandler,
                             PaymentHandler paymentHandler) {
        this(loginHandler, logoutHandler, pingHandler, menuHandler, tableHandler, orderHandler, paymentHandler, null, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, PingHandler pingHandler, MenuHandler menuHandler,
                             TableHandler tableHandler, OrderHandler orderHandler, PaymentHandler paymentHandler,
                             InventoryHandler inventoryHandler, DashboardHandler dashboardHandler) {
        this(loginHandler, null, pingHandler, menuHandler, tableHandler, orderHandler, paymentHandler, inventoryHandler, dashboardHandler, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, LogoutHandler logoutHandler, PingHandler pingHandler,
                             MenuHandler menuHandler, TableHandler tableHandler, OrderHandler orderHandler,
                             PaymentHandler paymentHandler, InventoryHandler inventoryHandler, DashboardHandler dashboardHandler) {
        this(loginHandler, logoutHandler, pingHandler, menuHandler, tableHandler, orderHandler, paymentHandler, inventoryHandler, dashboardHandler, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, PingHandler pingHandler, MenuHandler menuHandler,
                             TableHandler tableHandler, OrderHandler orderHandler, PaymentHandler paymentHandler,
                             InventoryHandler inventoryHandler, DashboardHandler dashboardHandler, EmployeeHandler employeeHandler) {
        this(loginHandler, null, pingHandler, menuHandler, tableHandler, orderHandler, paymentHandler, inventoryHandler, dashboardHandler, employeeHandler, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, LogoutHandler logoutHandler, PingHandler pingHandler,
                             MenuHandler menuHandler, TableHandler tableHandler, OrderHandler orderHandler,
                             PaymentHandler paymentHandler, InventoryHandler inventoryHandler, DashboardHandler dashboardHandler,
                             EmployeeHandler employeeHandler) {
        this(loginHandler, logoutHandler, pingHandler, menuHandler, tableHandler, orderHandler, paymentHandler, inventoryHandler, dashboardHandler, employeeHandler, null);
    }

    public RequestDispatcher(LoginHandler loginHandler, PingHandler pingHandler, MenuHandler menuHandler,
                             TableHandler tableHandler, OrderHandler orderHandler, PaymentHandler paymentHandler,
                             InventoryHandler inventoryHandler, DashboardHandler dashboardHandler, EmployeeHandler employeeHandler,
                             CsvHandler csvHandler) {
        this(loginHandler, null, pingHandler, menuHandler, tableHandler, orderHandler, paymentHandler, inventoryHandler, dashboardHandler, employeeHandler, csvHandler);
    }

    public RequestDispatcher(LoginHandler loginHandler, LogoutHandler logoutHandler, PingHandler pingHandler,
                             MenuHandler menuHandler, TableHandler tableHandler, OrderHandler orderHandler,
                             PaymentHandler paymentHandler, InventoryHandler inventoryHandler, DashboardHandler dashboardHandler,
                             EmployeeHandler employeeHandler, CsvHandler csvHandler) {
        this.loginHandler = loginHandler;
        this.logoutHandler = logoutHandler;
        this.pingHandler = pingHandler;
        this.menuHandler = menuHandler;
        this.tableHandler = tableHandler;
        this.orderHandler = orderHandler;
        this.paymentHandler = paymentHandler;
        this.inventoryHandler = inventoryHandler;
        this.dashboardHandler = dashboardHandler;
        this.employeeHandler = employeeHandler;
        this.csvHandler = csvHandler;
    }

    public ResponseEnvelope<?> dispatch(Object incoming) {
        if (!(incoming instanceof RequestEnvelope<?> request)) {
            return ResponseBuilder.failure(null, ErrorCode.VALIDATION_ERROR, "Gói yêu cầu không hợp lệ.");
        }
        if (request.getType() == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Thiếu hành động.");
        }

        if (request.getType() == CommandType.PING) {
            return dispatchPing(request);
        }
        if (request.getType() == CommandType.LOGIN) {
            return dispatchLogin(request);
        }
        if (request.getType() == CommandType.LOGOUT) {
            return dispatchLogout(request);
        }
        if (request.getType() == CommandType.AUTH_CHANGE_PASSWORD) {
            return dispatchChangePassword(request);
        }
        if (isMenuCommand(request.getType())) {
            return dispatchMenu(request);
        }
        if (isTableCommand(request.getType())) {
            return dispatchTable(request);
        }
        if (isOrderCommand(request.getType())) {
            return dispatchOrder(request);
        }
        if (isPaymentCommand(request.getType())) {
            return dispatchPayment(request);
        }
        if (isInventoryCommand(request.getType())) {
            return dispatchInventory(request);
        }
        if (request.getType() == CommandType.DASHBOARD_SUMMARY) {
            return dispatchDashboard(request);
        }
        if (isEmployeeCommand(request.getType())) {
            return dispatchEmployee(request);
        }
        if (isCsvCommand(request.getType())) {
            return dispatchCsv(request);
        }
        return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Hành động không được hỗ trợ.");
    }

    private ResponseEnvelope<?> dispatchPing(RequestEnvelope<?> request) {
        Object payload = request.getPayload();
        PingRequest pingRequest = payload instanceof PingRequest typedPayload ? typedPayload : new PingRequest();
        return pingHandler.handle(new RequestEnvelope<>(
                request.getRequestId(),
                request.getType(),
                request.getAuthToken(),
                pingRequest
        ));
    }

    private ResponseEnvelope<?> dispatchLogin(RequestEnvelope<?> request) {
        Object payload = request.getPayload();
        if (!(payload instanceof LoginRequest loginRequest)) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Dữ liệu đăng nhập không hợp lệ.");
        }
        return loginHandler.handle(new RequestEnvelope<>(
                request.getRequestId(),
                request.getType(),
                request.getAuthToken(),
                loginRequest
        ));
    }

    private ResponseEnvelope<?> dispatchLogout(RequestEnvelope<?> request) {
        if (logoutHandler == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Chưa cấu hình xử lý đăng xuất.");
        }
        return logoutHandler.handle(request);
    }

    private ResponseEnvelope<?> dispatchChangePassword(RequestEnvelope<?> request) {
        Object payload = request.getPayload();
        if (!(payload instanceof ChangePasswordRequest changePasswordRequest)) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Dữ liệu đổi mật khẩu không hợp lệ.");
        }
        return loginHandler.handleChangePassword(new RequestEnvelope<>(
                request.getRequestId(),
                request.getType(),
                request.getAuthToken(),
                changePasswordRequest
        ));
    }

    private ResponseEnvelope<?> dispatchMenu(RequestEnvelope<?> request) {
        if (menuHandler == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Chưa cấu hình xử lý thực đơn.");
        }
        return menuHandler.handle(request);
    }

    private ResponseEnvelope<?> dispatchTable(RequestEnvelope<?> request) {
        if (tableHandler == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Chưa cấu hình xử lý bàn.");
        }
        return tableHandler.handle(request);
    }

    private ResponseEnvelope<?> dispatchOrder(RequestEnvelope<?> request) {
        if (orderHandler == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Chưa cấu hình xử lý đơn hàng.");
        }
        return orderHandler.handle(request);
    }

    private ResponseEnvelope<?> dispatchPayment(RequestEnvelope<?> request) {
        if (paymentHandler == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Chưa cấu hình xử lý thanh toán.");
        }
        return paymentHandler.handle(request);
    }

    private ResponseEnvelope<?> dispatchInventory(RequestEnvelope<?> request) {
        if (inventoryHandler == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Chưa cấu hình xử lý kho.");
        }
        return inventoryHandler.handle(request);
    }

    private ResponseEnvelope<?> dispatchDashboard(RequestEnvelope<?> request) {
        if (dashboardHandler == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Chưa cấu hình xử lý tổng quan.");
        }
        return dashboardHandler.handle(request);
    }

    private ResponseEnvelope<?> dispatchEmployee(RequestEnvelope<?> request) {
        if (employeeHandler == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Chưa cấu hình xử lý nhân viên.");
        }
        return employeeHandler.handle(request);
    }

    private ResponseEnvelope<?> dispatchCsv(RequestEnvelope<?> request) {
        if (csvHandler == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Chưa cấu hình xử lý CSV.");
        }
        return csvHandler.handle(request);
    }

    private static boolean isMenuCommand(CommandType commandType) {
        return commandType == CommandType.MENU_CREATE
                || commandType == CommandType.MENU_UPDATE
                || commandType == CommandType.MENU_DELETE
                || commandType == CommandType.MENU_SEARCH
                || commandType == CommandType.MENU_LIST;
    }

    private static boolean isTableCommand(CommandType commandType) {
        return commandType == CommandType.TABLE_CREATE
                || commandType == CommandType.TABLE_UPDATE
                || commandType == CommandType.TABLE_DELETE
                || commandType == CommandType.TABLE_LIST;
    }

    private static boolean isOrderCommand(CommandType commandType) {
        return commandType == CommandType.ORDER_CREATE
                || commandType == CommandType.ORDER_OPEN_BY_TABLE
                || commandType == CommandType.ORDER_CHECKOUT;
    }

    private static boolean isPaymentCommand(CommandType commandType) {
        return commandType == CommandType.PAYMENT_PROCESS
                || commandType == CommandType.PAYMENT_HISTORY;
    }

    private static boolean isInventoryCommand(CommandType commandType) {
        return commandType == CommandType.INVENTORY_LIST
                || commandType == CommandType.INVENTORY_CREATE
                || commandType == CommandType.INVENTORY_UPDATE
                || commandType == CommandType.INVENTORY_DELETE
                || commandType == CommandType.INVENTORY_STOCK_IN
                || commandType == CommandType.INVENTORY_STOCK_OUT
                || commandType == CommandType.INVENTORY_LOGS
                || commandType == CommandType.INVENTORY_LOW_STOCK;
    }

    private static boolean isEmployeeCommand(CommandType commandType) {
        return commandType == CommandType.EMPLOYEE_LIST
                || commandType == CommandType.EMPLOYEE_CREATE
                || commandType == CommandType.EMPLOYEE_UPDATE
                || commandType == CommandType.EMPLOYEE_DELETE;
    }

    private static boolean isCsvCommand(CommandType commandType) {
        return commandType == CommandType.CSV_IMPORT
                || commandType == CommandType.CSV_EXPORT;
    }
}
