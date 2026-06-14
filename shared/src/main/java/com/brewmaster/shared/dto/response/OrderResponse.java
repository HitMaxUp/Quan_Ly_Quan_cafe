package com.brewmaster.shared.dto.response;

import com.brewmaster.shared.enums.OrderStatus;
import com.brewmaster.shared.enums.OrderType;
import com.brewmaster.shared.enums.PaymentStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private OrderType orderType;
    private String pickupNumber;
    private Long tableId;
    private String tableName;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items = new ArrayList<>();

    public OrderResponse() {
    }

    public OrderResponse(long id, long tableId, String tableName, OrderStatus status, BigDecimal totalAmount,
                         LocalDateTime createdAt, List<OrderItemResponse> items) {
        this(id, OrderType.TABLE_SERVICE, null, tableId, tableName, status, PaymentStatus.UNPAID, totalAmount, createdAt, items);
    }

    public OrderResponse(long id, OrderType orderType, String pickupNumber, Long tableId, String tableName,
                         OrderStatus status, PaymentStatus paymentStatus, BigDecimal totalAmount,
                         LocalDateTime createdAt, List<OrderItemResponse> items) {
        this.id = id;
        this.orderType = orderType;
        this.pickupNumber = pickupNumber;
        this.tableId = tableId;
        this.tableName = tableName;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    public long getId() {
        return id;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public String getPickupNumber() {
        return pickupNumber;
    }

    public Long getTableId() {
        return tableId;
    }

    public String getTableName() {
        return tableName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }
}
