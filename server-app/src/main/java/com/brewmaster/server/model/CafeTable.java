package com.brewmaster.server.model;

import com.brewmaster.shared.enums.TableStatus;

public class CafeTable {
    private final long id;
    private final String tableCode;
    private final String tableName;
    private final int capacity;
    private final TableStatus status;

    public CafeTable(long id, String tableCode, String tableName, int capacity, TableStatus status) {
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
