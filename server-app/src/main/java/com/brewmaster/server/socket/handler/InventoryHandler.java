package com.brewmaster.server.socket.handler;

import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.server.model.UserSession;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.server.service.InventoryService;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.dto.request.IngredientDeleteRequest;
import com.brewmaster.shared.dto.request.IngredientRequest;
import com.brewmaster.shared.dto.request.StockAdjustmentRequest;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class InventoryHandler {
    private final InventoryService inventoryService;
    private final SessionManager sessionManager;

    public InventoryHandler(InventoryService inventoryService, SessionManager sessionManager) {
        this.inventoryService = inventoryService;
        this.sessionManager = sessionManager;
    }

    public ResponseEnvelope<?> handle(RequestEnvelope<?> request) {
        ResponseEnvelope<Void> authFailure = validateInventoryPermission(request);
        if (authFailure != null) {
            return authFailure;
        }

        try {
            CommandType command = request.getType();
            UserSession session = sessionManager.resolve(request.getAuthToken()).orElse(null);
            if (session == null) {
                return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_SESSION_EXPIRED, "Phiên đăng nhập đã hết hạn.");
            }
            if (command == CommandType.INVENTORY_CREATE) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tạo nguyên liệu.", inventoryService.create((IngredientRequest) request.getPayload()));
            }
            if (command == CommandType.INVENTORY_UPDATE) {
                return ResponseBuilder.success(request.getRequestId(), "Đã cập nhật nguyên liệu.", inventoryService.update((IngredientRequest) request.getPayload()));
            }
            if (command == CommandType.INVENTORY_DELETE) {
                inventoryService.delete((IngredientDeleteRequest) request.getPayload());
                return ResponseBuilder.success(request.getRequestId(), "Đã xóa nguyên liệu.", null);
            }
            if (command == CommandType.INVENTORY_STOCK_IN) {
                return ResponseBuilder.success(request.getRequestId(), "Đã nhập kho.", inventoryService.stockIn((StockAdjustmentRequest) request.getPayload(), session.getUserId()));
            }
            if (command == CommandType.INVENTORY_STOCK_OUT) {
                return ResponseBuilder.success(request.getRequestId(), "Đã xuất kho.", inventoryService.stockOut((StockAdjustmentRequest) request.getPayload(), session.getUserId()));
            }
            if (command == CommandType.INVENTORY_LOGS) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tải nhật ký kho.", inventoryService.logs());
            }
            if (command == CommandType.INVENTORY_LOW_STOCK) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tải cảnh báo tồn kho.", inventoryService.lowStock());
            }
            if (command == CommandType.INVENTORY_LIST) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tải danh sách nguyên liệu.", inventoryService.listAll());
            }
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Thao tác kho không được hỗ trợ.");
        } catch (ClassCastException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Dữ liệu kho không hợp lệ.");
        } catch (ValidationException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, exception.getMessage());
        } catch (DataAccessException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.SERVER_ERROR, "Thao tác kho thất bại.");
        }
    }

    private ResponseEnvelope<Void> validateInventoryPermission(RequestEnvelope<?> request) {
        if (request == null || request.getType() == null) {
            return ResponseBuilder.failure(null, ErrorCode.VALIDATION_ERROR, "Yêu cầu kho không hợp lệ.");
        }
        UserSession session = sessionManager.resolve(request.getAuthToken()).orElse(null);
        if (session == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_SESSION_EXPIRED, "Phiên đăng nhập đã hết hạn.");
        }
        if (!session.getPermissions().contains(Permission.INVENTORY_MANAGE.name())) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_PERMISSION_DENIED, "Bạn không có quyền quản lý kho.");
        }
        return null;
    }
}
