package com.brewmaster.shared.dto.request;

import com.brewmaster.shared.enums.TableStatus;

import java.io.Serializable;

public class CafeTableRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String tableName;
    private int capacity;
    private TableStatus status;

    public CafeTableRequest() {
    }

    public CafeTableRequest(Long id, String tableName, int capacity, TableStatus status) {
        this.id = id;
        this.tableName = tableName;
        this.capacity = capacity;
        this.status = status;
    }

    public Long getId() {
        return id;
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
