package com.brewmaster.server.socket.handler;

import com.brewmaster.server.dao.DataAccessException;
import com.brewmaster.server.model.UserSession;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.server.service.OrderService;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.dto.request.CreateOrderRequest;
import com.brewmaster.shared.dto.request.TableOrderRequest;
import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public class OrderHandler {
    private final OrderService orderService;
    private final SessionManager sessionManager;

    public OrderHandler(OrderService orderService, SessionManager sessionManager) {
        this.orderService = orderService;
        this.sessionManager = sessionManager;
    }

    public ResponseEnvelope<?> handle(RequestEnvelope<?> request) {
        UserSession session = sessionManager.resolve(request == null ? null : request.getAuthToken()).orElse(null);
        if (session == null) {
            return ResponseBuilder.failure(request == null ? null : request.getRequestId(), ErrorCode.AUTH_SESSION_EXPIRED, "Phiên đăng nhập đã hết hạn.");
        }
        if (!session.getPermissions().contains(Permission.ORDER_CREATE.name())) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.AUTH_PERMISSION_DENIED, "Bạn không có quyền tạo đơn.");
        }

        try {
            if (request.getType() == CommandType.ORDER_CREATE) {
                return ResponseBuilder.success(
                        request.getRequestId(),
                        "Đã lưu đơn.",
                        orderService.create((CreateOrderRequest) request.getPayload(), session.getUserId())
                );
            }
            if (request.getType() == CommandType.ORDER_OPEN_BY_TABLE) {
                return ResponseBuilder.success(
                        request.getRequestId(),
                        "Đã tải đơn đang mở.",
                        orderService.findOpenByTable((TableOrderRequest) request.getPayload())
                );
            }
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Thao tác đơn hàng không được hỗ trợ.");
        } catch (ClassCastException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, "Dữ liệu đơn hàng không hợp lệ.");
        } catch (ValidationException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.VALIDATION_ERROR, exception.getMessage());
        } catch (DataAccessException exception) {
            return ResponseBuilder.failure(request.getRequestId(), ErrorCode.SERVER_ERROR, "Thao tác đơn hàng thất bại.");
        }
    }
}
