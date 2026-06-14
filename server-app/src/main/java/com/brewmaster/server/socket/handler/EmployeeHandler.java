package com.brewmaster.server.socket.handler;

import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.server.model.UserSession;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.server.service.EmployeeService;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.dto.request.EmployeeDeleteRequest;
import com.brewmaster.shared.dto.request.EmployeeRequest;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class EmployeeHandler {
    private final EmployeeService employeeService;
    private final SessionManager sessionManager;

    public EmployeeHandler(EmployeeService employeeService, SessionManager sessionManager) {
        this.employeeService = employeeService;
        this.sessionManager = sessionManager;
    }

    public ResponseEnvelope<?> handle(RequestEnvelope<?> request) {
        ResponseEnvelope<Void> authFailure = validateEmployeePermission(request);
        if (authFailure != null) {
            return authFailure;
        }

        try {
            CommandType command = request.getType();
            if (command == CommandType.EMPLOYEE_CREATE) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tạo nhân viên.", employeeService.create((EmployeeRequest) request.getPayload()));
            }
            if (command == CommandType.EMPLOYEE_UPDATE) {
                return ResponseBuilder.success(request.getRequestId(), "Đã cập nhật nhân viên.", employeeService.update((EmployeeRequest) request.getPayload()));
            }
            if (command == CommandType.EMPLOYEE_DELETE) {
                employeeService.delete((EmployeeDeleteRequest) request.getPayload());
                return ResponseBuilder.success(request.getRequestId(), "Đã vô hiệu hóa nhân viên.", null);
            }
            if (command == CommandType.EMPLOYEE_LIST) {
                return ResponseBuilder.success(request.getRequestId(), "Đã tải danh sách nhân viên.", employeeService.listAll());
            }
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Thao tác nhân viên không được hỗ trợ.");
        } catch (ClassCastException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Dữ liệu nhân viên không hợp lệ.");
        } catch (ValidationException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, exception.getMessage());
        } catch (DataAccessException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.SERVER_ERROR, "Thao tác nhân viên thất bại.");
        }
    }

    private ResponseEnvelope<Void> validateEmployeePermission(RequestEnvelope<?> request) {
        if (request == null || request.getType() == null) {
            return ResponseBuilder.failure(null, ErrorCode.VALIDATION_ERROR, "Yêu cầu nhân viên không hợp lệ.");
        }
        UserSession session = sessionManager.resolve(request.getAuthToken()).orElse(null);
        if (session == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_SESSION_EXPIRED, "Phiên đăng nhập đã hết hạn.");
        }
        if (!session.getPermissions().contains(Permission.EMPLOYEE_MANAGE.name())) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_PERMISSION_DENIED, "Bạn không có quyền quản lý nhân viên.");
        }
        return null;
    }
}
