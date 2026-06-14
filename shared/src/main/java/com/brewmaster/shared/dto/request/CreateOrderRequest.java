package com.brewmaster.shared.dto.request;

import com.brewmaster.shared.enums.OrderType;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CreateOrderRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private OrderType orderType = OrderType.TAKEAWAY;
    private Long tableId;
    private List<OrderItemRequest> items = new ArrayList<>();

    public CreateOrderRequest() {
    }

    public CreateOrderRequest(long tableId, List<OrderItemRequest> items) {
        this(OrderType.TABLE_SERVICE, tableId, items);
    }

    public CreateOrderRequest(OrderType orderType, Long tableId, List<OrderItemRequest> items) {
        this.orderType = orderType == null ? OrderType.TAKEAWAY : orderType;
        this.tableId = tableId;
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public Long getTableId() {
        return tableId;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }
}
