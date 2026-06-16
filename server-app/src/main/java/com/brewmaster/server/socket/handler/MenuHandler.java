package com.brewmaster.server.socket.handler;

import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.server.model.UserSession;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.server.service.MenuService;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.dto.request.MenuItemDeleteRequest;
import com.brewmaster.shared.dto.request.MenuItemRequest;
import com.brewmaster.shared.dto.request.MenuItemSearchRequest;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class MenuHandler {
    private final MenuService menuService;
    private final SessionManager sessionManager;

    public MenuHandler(MenuService menuService, SessionManager sessionManager) {
        this.menuService = menuService;
        this.sessionManager = sessionManager;
    }

    public ResponseEnvelope<?> handle(RequestEnvelope<?> request) {
        ResponseEnvelope<Void> authFailure = validateMenuPermission(request);
        if (authFailure != null) {
            return authFailure;
        }

        try {
            CommandType command = request.getType();
            if (command == CommandType.MENU_CREATE) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tạo món.", menuService.create((MenuItemRequest) request.getPayload()));
            }
            if (command == CommandType.MENU_UPDATE) {
                return ResponseBuilder.success(request.getRequestId(), "Đã cập nhật món.", menuService.update((MenuItemRequest) request.getPayload()));
            }
            if (command == CommandType.MENU_DELETE) {
                menuService.delete((MenuItemDeleteRequest) request.getPayload());
                return ResponseBuilder.success(request.getRequestId(), "Đã xóa món khỏi danh sách.", null);
            }
            if (command == CommandType.MENU_SEARCH) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tìm món.", menuService.search((MenuItemSearchRequest) request.getPayload()));
            }
            if (command == CommandType.MENU_LIST) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tải danh sách món.", menuService.listAll());
            }
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Thao tác thực đơn không được hỗ trợ.");
        } catch (ClassCastException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Dữ liệu thực đơn không hợp lệ.");
        } catch (ValidationException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, exception.getMessage());
        } catch (DataAccessException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.SERVER_ERROR, "Thao tác thực đơn thất bại.");
        }
    }

    private ResponseEnvelope<Void> validateMenuPermission(RequestEnvelope<?> request) {
        if (request == null || request.getType() == null) {
            return ResponseBuilder.failure(null, ErrorCode.VALIDATION_ERROR, "Yêu cầu thực đơn không hợp lệ.");
        }
        UserSession session = sessionManager.resolve(request.getAuthToken()).orElse(null);
        if (session == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_SESSION_EXPIRED, "Phiên đăng nhập đã hết hạn.");
        }
        Permission requiredPermission = request.getType() == CommandType.MENU_LIST || request.getType() == CommandType.MENU_SEARCH
                ? Permission.MENU_VIEW
                : Permission.MENU_MANAGE;
        if (!session.getPermissions().contains(requiredPermission.name())) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_PERMISSION_DENIED, "Bạn không có quyền quản lý thực đơn.");
        }
        return null;
    }
}
