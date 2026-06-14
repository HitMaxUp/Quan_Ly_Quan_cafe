package com.brewmaster.server.socket.handler;

import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.server.service.AccountLockedException;
import com.brewmaster.server.service.AuthService;
import com.brewmaster.server.service.AuthenticationException;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.shared.dto.request.ChangePasswordRequest;
import com.brewmaster.shared.dto.request.LoginRequest;
import com.brewmaster.shared.dto.response.LoginResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class LoginHandler {
    private final AuthService authService;

    public LoginHandler(AuthService authService) {
        this.authService = authService;
    }

    public ResponseEnvelope<LoginResponse> handle(RequestEnvelope<LoginRequest> request) {
        String requestId = request == null ? null : request.getRequestId();
        if (request == null || request.getType() != CommandType.LOGIN) {
            return failure(requestId, ErrorCode.VALIDATION_ERROR, "Yêu cầu đăng nhập không hợp lệ.");
        }
        try {
            LoginResponse response = authService.login(request.getPayload());
            return ResponseBuilder.success(requestId, "Đăng nhập thành công.", response);
        } catch (ValidationException exception) {
            return failure(requestId, ErrorCode.VALIDATION_ERROR, exception.getMessage());
        } catch (AuthenticationException exception) {
            return failure(requestId, ErrorCode.AUTH_INVALID_CREDENTIALS, "Tên đăng nhập hoặc mật khẩu không đúng.");
        } catch (AccountLockedException exception) {
            return failure(requestId, ErrorCode.AUTH_ACCOUNT_LOCKED, exception.getMessage());
        } catch (DataAccessException exception) {
            return failure(requestId, ErrorCode.SERVER_ERROR, "Không thể đăng nhập lúc này.");
        }
    }

    public ResponseEnvelope<Void> handleChangePassword(RequestEnvelope<ChangePasswordRequest> request) {
        String requestId = request == null ? null : request.getRequestId();
        if (request == null || request.getType() != CommandType.AUTH_CHANGE_PASSWORD) {
            return ResponseBuilder.failure(requestId, ErrorCode.VALIDATION_ERROR, "Yêu cầu đổi mật khẩu không hợp lệ.");
        }
        try {
            authService.changePassword(request.getAuthToken(), request.getPayload());
            return ResponseBuilder.success(requestId, "Đã đổi mật khẩu.", null);
        } catch (ValidationException exception) {
            return ResponseBuilder.failure(requestId, ErrorCode.VALIDATION_ERROR, exception.getMessage());
        } catch (AuthenticationException exception) {
            return ResponseBuilder.failure(requestId, ErrorCode.AUTH_INVALID_CREDENTIALS, exception.getMessage());
        } catch (DataAccessException exception) {
            return ResponseBuilder.failure(requestId, ErrorCode.SERVER_ERROR, "Không thể đổi mật khẩu lúc này.");
        }
    }

    private static ResponseEnvelope<LoginResponse> failure(String requestId, ErrorCode code, String message) {
        ResponseEnvelope<Void> response = ResponseBuilder.failure(requestId, code, message);
        return new ResponseEnvelope<>(response.getRequestId(), false, response.getCode(), response.getMessage(), null, response.getError());
    }
}
