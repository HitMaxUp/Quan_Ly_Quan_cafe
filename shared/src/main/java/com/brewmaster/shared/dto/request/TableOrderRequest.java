package com.brewmaster.shared.dto.request;

import java.io.Serializable;

public class TableOrderRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private long tableId;

    public TableOrderRequest() {
    }

    public TableOrderRequest(long tableId) {
        this.tableId = tableId;
    }

    public long getTableId() {
        return tableId;
    }
}
