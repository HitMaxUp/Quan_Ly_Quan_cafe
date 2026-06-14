package com.brewmaster.shared.dto.request;

import com.brewmaster.shared.enums.CsvEntityType;

import java.io.Serializable;

public class CsvImportRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private CsvEntityType entityType;
    private String csvContent;

    public CsvImportRequest() {
    }

    public CsvImportRequest(CsvEntityType entityType, String csvContent) {
        this.entityType = entityType;
        this.csvContent = csvContent;
    }

    public CsvEntityType getEntityType() {
        return entityType;
    }

    public String getCsvContent() {
        return csvContent;
    }
}
