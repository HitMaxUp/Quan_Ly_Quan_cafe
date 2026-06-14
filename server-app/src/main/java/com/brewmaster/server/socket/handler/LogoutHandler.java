package com.brewmaster.server.socket.handler;

import com.brewmaster.server.service.AuthService;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class LogoutHandler {
    private final AuthService authService;

    public LogoutHandler(AuthService authService) {
        this.authService = authService;
    }

    public ResponseEnvelope<Void> handle(RequestEnvelope<?> request) {
        if (request == null || request.getType() != CommandType.LOGOUT) {
            return ResponseBuilder.failure(request == null ? null : request.getRequestId(),
                    ErrorCode.VALIDATION_ERROR, "Yêu cầu đăng xuất không hợp lệ.");
        }
        authService.logout(request.getAuthToken());
        return ResponseBuilder.success(request.getRequestId(), "Đăng xuất thành công.", null);
    }
}
