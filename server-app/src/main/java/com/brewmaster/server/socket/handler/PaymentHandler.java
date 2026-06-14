package com.brewmaster.server.socket.handler;

import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.server.model.UserSession;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.server.service.PaymentService;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.dto.request.PaymentRequest;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class PaymentHandler {
    private final PaymentService paymentService;
    private final SessionManager sessionManager;

    public PaymentHandler(PaymentService paymentService, SessionManager sessionManager) {
        this.paymentService = paymentService;
        this.sessionManager = sessionManager;
    }

    public ResponseEnvelope<?> handle(RequestEnvelope<?> request) {
        UserSession session = sessionManager.resolve(request == null ? null : request.getAuthToken()).orElse(null);
        if (session == null) {
            return ResponseBuilder.failure(request == null ? null : request.getRequestId(), ErrorCode.AUTH_SESSION_EXPIRED, "Phiên đăng nhập đã hết hạn.");
        }
        if (!session.getPermissions().contains(Permission.ORDER_CHECKOUT.name())) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_PERMISSION_DENIED, "Bạn không có quyền thanh toán.");
        }

        try {
            if (request.getType() == CommandType.PAYMENT_PROCESS) {
                return ResponseBuilder.success(
                        request.getRequestId(),
                        "Đã thanh toán.",
                        paymentService.process((PaymentRequest) request.getPayload(), session.getUserId())
                );
            }
            if (request.getType() == CommandType.PAYMENT_HISTORY) {
                return ResponseBuilder.success(
                        request.getRequestId(),
                        session.getRole().name().equals("STAFF")
                                ? "Đã tải lịch sử bán hàng trong ca hôm nay."
                                : "Đã tải lịch sử hóa đơn.",
                        paymentService.historyForSession(session.getUserId(), session.getRole())
                );
            }
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Thao tác thanh toán không được hỗ trợ.");
        } catch (ClassCastException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Dữ liệu thanh toán không hợp lệ.");
        } catch (ValidationException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, exception.getMessage());
        } catch (DataAccessException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.SERVER_ERROR, "Thao tác thanh toán thất bại.");
        }
    }
}
