package com.brewmaster.shared.dto.response;

import com.brewmaster.shared.enums.CsvEntityType;

import java.io.Serializable;
import java.util.List;

public class CsvResultResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final CsvEntityType entityType;
    private final String csvContent;
    private final int successCount;
    private final int failureCount;
    private final List<String> errors;

    public CsvResultResponse(CsvEntityType entityType, String csvContent, int successCount, int failureCount, List<String> errors) {
        this.entityType = entityType;
        this.csvContent = csvContent;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.errors = errors == null ? List.of() : List.copyOf(errors);
    }

    public CsvEntityType getEntityType() {
        return entityType;
    }

    public String getCsvContent() {
        return csvContent;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public List<String> getErrors() {
        return errors;
    }
}
