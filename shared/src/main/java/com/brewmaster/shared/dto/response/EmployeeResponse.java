package com.brewmaster.shared.dto.response;

import com.brewmaster.shared.enums.Role;
import com.brewmaster.shared.enums.UserStatus;

import java.io.Serializable;

public class EmployeeResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long employeeId;
    private final String employeeCode;
    private final long userId;
    private final String username;
    private final String fullName;
    private final String phone;
    private final String email;
    private final Role role;
    private final UserStatus status;

    public EmployeeResponse(long employeeId, String employeeCode, long userId, String username, String fullName,
                            String phone, String email, Role role, UserStatus status) {
        this.employeeId = employeeId;
        this.employeeCode = employeeCode;
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    public long getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }
}
