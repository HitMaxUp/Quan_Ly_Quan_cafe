package com.brewmaster.shared.dto.request;

import java.io.Serializable;

public class EmployeeDeleteRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private long employeeId;

    public EmployeeDeleteRequest() {
    }

    public EmployeeDeleteRequest(long employeeId) {
        this.employeeId = employeeId;
    }

    public long getEmployeeId() {
        return employeeId;
    }
}
