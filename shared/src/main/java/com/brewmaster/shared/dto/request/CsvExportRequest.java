package com.brewmaster.shared.dto.request;

import com.brewmaster.shared.enums.CsvEntityType;

import java.io.Serializable;

public class CsvExportRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private CsvEntityType entityType;

    public CsvExportRequest() {
    }

    public CsvExportRequest(CsvEntityType entityType) {
        this.entityType = entityType;
    }

    public CsvEntityType getEntityType() {
        return entityType;
    }
}
