package com.brewmaster.server.model;

import com.brewmaster.shared.enums.OrderType;

import java.util.ArrayList;
import java.util.List;

public class NewOrder {
    private final OrderType orderType;
    private final Long tableId;
    private final long userId;
    private final List<NewOrderItem> items;

    public NewOrder(long tableId, long userId, List<NewOrderItem> items) {
        this(OrderType.TABLE_SERVICE, tableId, userId, items);
    }

    public NewOrder(OrderType orderType, Long tableId, long userId, List<NewOrderItem> items) {
        this.orderType = orderType == null ? OrderType.TAKEAWAY : orderType;
        this.tableId = tableId;
        this.userId = userId;
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public Long getTableId() {
        return tableId;
    }

    public long getUserId() {
        return userId;
    }

    public List<NewOrderItem> getItems() {
        return new ArrayList<>(items);
    }
}
