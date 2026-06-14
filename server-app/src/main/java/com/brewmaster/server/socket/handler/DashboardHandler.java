package com.brewmaster.server.socket.handler;

import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.server.model.UserSession;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.server.service.DashboardService;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class DashboardHandler {
    private final DashboardService dashboardService;
    private final SessionManager sessionManager;

    public DashboardHandler(DashboardService dashboardService, SessionManager sessionManager) {
        this.dashboardService = dashboardService;
        this.sessionManager = sessionManager;
    }

    public ResponseEnvelope<?> handle(RequestEnvelope<?> request) {
        if (request == null || request.getType() != CommandType.DASHBOARD_SUMMARY) {
            return ResponseBuilder.failure(null, ErrorCode.VALIDATION_ERROR, "Yêu cầu tổng quan không hợp lệ.");
        }
        UserSession session = sessionManager.resolve(request.getAuthToken()).orElse(null);
        if (session == null) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_SESSION_EXPIRED, "Phiên đăng nhập đã hết hạn.");
        }
        if (!session.getPermissions().contains(Permission.DASHBOARD_VIEW.name())) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_PERMISSION_DENIED, "Bạn không có quyền xem tổng quan.");
        }
        try {
            return ResponseBuilder.success(request.getRequestId(), "Đã tải tổng quan.", dashboardService.summary());
        } catch (DataAccessException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.SERVER_ERROR, "Thao tác tổng quan thất bại.");
        }
    }
}
