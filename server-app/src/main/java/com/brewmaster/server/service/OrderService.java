package com.brewmaster.server.service;

import com.brewmaster.server.dao.OrderDAO;
import com.brewmaster.server.model.NewOrder;
import com.brewmaster.server.model.NewOrderItem;
import com.brewmaster.server.model.Order;
import com.brewmaster.server.model.OrderItem;
import com.brewmaster.shared.dto.request.CreateOrderRequest;
import com.brewmaster.shared.dto.request.OrderItemRequest;
import com.brewmaster.shared.dto.request.TableOrderRequest;
import com.brewmaster.shared.dto.response.OrderItemResponse;
import com.brewmaster.shared.dto.response.OrderResponse;
import com.brewmaster.shared.enums.OrderType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class OrderService {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderService.class);

    private final OrderDAO orderDAO;
    private final AuditService auditService;

    public OrderService(OrderDAO orderDAO, AuditService auditService) {
        this.orderDAO = orderDAO;
        this.auditService = auditService;
    }

    public OrderResponse create(CreateOrderRequest request, long userId) {
        validateRequest(request);
        List<NewOrderItem> items = request.getItems().stream()
                .map(item -> new NewOrderItem(item.getMenuItemId(), item.getQuantity()))
                .toList();
        OrderResponse response = toResponse(orderDAO.create(new NewOrder(request.getOrderType(), request.getTableId(), userId, items)));
        auditService.record(userId, "CREATE_ORDER", "ORDER", response.getId(), AuditService.RESULT_SUCCESS,
                "Order saved type=" + response.getOrderType() + ", pickup=" + response.getPickupNumber()
                        + ", tableId=" + response.getTableId() + ", total=" + response.getTotalAmount());
        LOGGER.info("Order created orderId={} type={} pickup={} tableId={} userId={} total={}",
                response.getId(), response.getOrderType(), response.getPickupNumber(), response.getTableId(), userId, response.getTotalAmount());
        return response;
    }

    public OrderResponse findOpenByTable(TableOrderRequest request) {
        if (request == null || request.getTableId() <= 0) {
            throw new ValidationException("Vui lòng chọn điểm giao hợp lệ.");
        }
        Order order = orderDAO.findOpenByTable(request.getTableId());
        return order == null ? null : toResponse(order);
    }

    private static void validateRequest(CreateOrderRequest request) {
        if (request == null) {
            throw new ValidationException("Dữ liệu đơn hàng là bắt buộc.");
        }
        OrderType orderType = request.getOrderType() == null ? OrderType.TAKEAWAY : request.getOrderType();
        if (orderType == OrderType.TABLE_SERVICE && (request.getTableId() == null || request.getTableId() <= 0)) {
            throw new ValidationException("Vui lòng chọn bàn cho đơn phục vụ tại bàn.");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ValidationException("Đơn hàng phải có ít nhất một món.");
        }
        for (OrderItemRequest item : request.getItems()) {
            if (item == null || item.getMenuItemId() <= 0 || item.getQuantity() <= 0) {
                throw new ValidationException("Món và số lượng là bắt buộc.");
            }
        }
    }

    private static OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(OrderService::toResponse)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getOrderType(),
                order.getPickupNumber(),
                order.getTableId(),
                order.getTableName(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                items
        );
    }

    private static OrderItemResponse toResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getMenuItemId(),
                item.getItemName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
        );
    }
}
