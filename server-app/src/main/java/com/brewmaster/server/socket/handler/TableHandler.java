package com.brewmaster.server.socket.handler;

import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.server.model.UserSession;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.server.service.TableService;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.dto.request.CafeTableDeleteRequest;
import com.brewmaster.shared.dto.request.CafeTableRequest;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class TableHandler {
    private final TableService tableService;
    private final SessionManager sessionManager;

    public TableHandler(TableService tableService, SessionManager sessionManager) {
        this.tableService = tableService;
        this.sessionManager = sessionManager;
    }

    public ResponseEnvelope<?> handle(RequestEnvelope<?> request) {
        ResponseEnvelope<Void> authFailure = validateTablePermission(request);
        if (authFailure != null) {
            return authFailure;
        }

        try {
            CommandType command = request.getType();
            if (command == CommandType.TABLE_CREATE) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tạo bàn.", tableService.create((CafeTableRequest) request.getPayload()));
            }
            if (command == CommandType.TABLE_UPDATE) {
                return ResponseBuilder.success(request.getRequestId(), "Đã cập nhật bàn.", tableService.update((CafeTableRequest) request.getPayload()));
            }
            if (command == CommandType.TABLE_DELETE) {
                tableService.delete((CafeTableDeleteRequest) request.getPayload());
                return ResponseBuilder.success(request.getRequestId(), "Đã xóa bàn.", null);
            }
            if (command == CommandType.TABLE_LIST) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tải danh sách bàn.", tableService.listAll());
            }
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Thao tác bàn không được hỗ trợ.");
        } catch (ClassCastException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Dữ liệu bàn không hợp lệ.");
        } catch (ValidationException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, exception.getMessage());
        } catch (DataAccessException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.SERVER_ERROR, "Thao tác bàn thất bại.");
        }
    }

    private ResponseEnvelope<Void> validateTablePermission(RequestEnvelope<?> request) {
        if (request == null || request.getType() == null) {
            return ResponseBuilder.failure(null, ErrorCode.VALIDATION_ERROR, "Yêu cầu bàn không hợp lệ.");
        }
        UserSession session = sessionManager.resolve(request.getAuthToken()).orElse(null);
        if (session == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_SESSION_EXPIRED, "Phiên đăng nhập đã hết hạn.");
        }
        Permission requiredPermission = request.getType() == CommandType.TABLE_LIST
                ? Permission.TABLE_VIEW
                : Permission.TABLE_MANAGE;
        if (!session.getPermissions().contains(requiredPermission.name())) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_PERMISSION_DENIED, "Bạn không có quyền quản lý bàn.");
        }
        return null;
    }
}
