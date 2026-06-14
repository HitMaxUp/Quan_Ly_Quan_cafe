package com.brewmaster.server.socket.handler;

import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.server.model.UserSession;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.server.service.CsvService;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.dto.request.CsvExportRequest;
import com.brewmaster.shared.dto.request.CsvImportRequest;
import com.brewmaster.shared.enums.CsvEntityType;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class CsvHandler {
    private final CsvService csvService;
    private final SessionManager sessionManager;

    public CsvHandler(CsvService csvService, SessionManager sessionManager) {
        this.csvService = csvService;
        this.sessionManager = sessionManager;
    }

    public ResponseEnvelope<?> handle(RequestEnvelope<?> request) {
        UserSession session = sessionManager.resolve(request == null ? null : request.getAuthToken()).orElse(null);
        if (session == null) {
            return ResponseBuilder.failure(request == null ? null : request.getRequestId(), ErrorCode.AUTH_SESSION_EXPIRED, "Phiên đăng nhập đã hết hạn.");
        }
        try {
            if (request.getType() == CommandType.CSV_EXPORT) {
                CsvExportRequest exportRequest = (CsvExportRequest) request.getPayload();
                if (exportRequest == null) {
                    throw new ValidationException("Dữ liệu xuất CSV là bắt buộc.");
                }
                validatePermission(session, Permission.CSV_EXPORT, exportRequest.getEntityType());
                return ResponseBuilder.success(request.getRequestId(), "Đã xuất CSV.", csvService.exportCsv(exportRequest));
            }
            if (request.getType() == CommandType.CSV_IMPORT) {
                CsvImportRequest importRequest = (CsvImportRequest) request.getPayload();
                if (importRequest == null) {
                    throw new ValidationException("Dữ liệu nhập CSV là bắt buộc.");
                }
                validatePermission(session, Permission.CSV_IMPORT, importRequest.getEntityType());
                return ResponseBuilder.success(request.getRequestId(), "Đã nhập CSV.", csvService.importCsv(importRequest));
            }
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Thao tác CSV không được hỗ trợ.");
        } catch (ClassCastException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Dữ liệu CSV không hợp lệ.");
        } catch (ValidationException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, exception.getMessage());
        } catch (DataAccessException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.SERVER_ERROR, "Thao tác CSV thất bại.");
        }
    }

    private static void validatePermission(UserSession session, Permission csvPermission, CsvEntityType entityType) {
        if (entityType == null) {
            throw new ValidationException("Loại dữ liệu CSV là bắt buộc.");
        }
        if (!session.getPermissions().contains(csvPermission.name())) {
            throw new ValidationException("Bạn không có quyền dùng CSV.");
        }
        Permission modulePermission = switch (entityType) {
            case MENU_ITEMS -> Permission.MENU_MANAGE;
            case INVENTORY -> Permission.INVENTORY_MANAGE;
            case EMPLOYEES -> Permission.EMPLOYEE_MANAGE;
        };
        if (!session.getPermissions().contains(modulePermission.name())) {
            throw new ValidationException("Bạn không có quyền thao tác dữ liệu " + entityType + ".");
        }
    }
}
