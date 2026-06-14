package com.brewmaster.server.model;

import com.brewmaster.shared.enums.OrderStatus;
import com.brewmaster.shared.enums.OrderType;
import com.brewmaster.shared.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private final long id;
    private final OrderType orderType;
    private final String pickupNumber;
    private final Long tableId;
    private final String tableName;
    private final OrderStatus status;
    private final PaymentStatus paymentStatus;
    private final BigDecimal totalAmount;
    private final LocalDateTime createdAt;
    private final List<OrderItem> items;

    public Order(long id, long tableId, String tableName, OrderStatus status, BigDecimal totalAmount,
                 LocalDateTime createdAt, List<OrderItem> items) {
        this(id, OrderType.TABLE_SERVICE, null, tableId, tableName, status, PaymentStatus.UNPAID, totalAmount, createdAt, items);
    }

    public Order(long id, OrderType orderType, String pickupNumber, Long tableId, String tableName,
                 OrderStatus status, PaymentStatus paymentStatus, BigDecimal totalAmount,
                 LocalDateTime createdAt, List<OrderItem> items) {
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

    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }
}
