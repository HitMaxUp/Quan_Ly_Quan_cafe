package com.brewmaster.shared.dto.response;

import com.brewmaster.shared.enums.TableStatus;

import java.io.Serializable;

public class CafeTableResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String tableCode;
    private String tableName;
    private int capacity;
    private TableStatus status;

    public CafeTableResponse() {
    }

    public CafeTableResponse(long id, String tableCode, String tableName, int capacity, TableStatus status) {
        this.id = id;
        this.tableCode = tableCode;
        this.tableName = tableName;
        this.capacity = capacity;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getTableCode() {
        return tableCode;
    }

    public String getTableName() {
        return tableName;
    }

    public int getCapacity() {
        return capacity;
    }

    public TableStatus getStatus() {
        return status;
    }
}
