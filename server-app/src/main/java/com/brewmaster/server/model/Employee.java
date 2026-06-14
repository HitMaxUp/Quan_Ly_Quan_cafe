package com.brewmaster.server.model;

import com.brewmaster.shared.enums.Role;
import com.brewmaster.shared.enums.UserStatus;

public class Employee {
    private final long employeeId;
    private final String employeeCode;
    private final long userId;
    private final String username;
    private final String fullName;
    private final String phoneEncrypted;
    private final String emailEncrypted;
    private final Role role;
    private final UserStatus status;

    public Employee(long employeeId, String employeeCode, long userId, String username, String fullName,
                    String phoneEncrypted, String emailEncrypted, Role role, UserStatus status) {
        this.employeeId = employeeId;
        this.employeeCode = employeeCode;
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.phoneEncrypted = phoneEncrypted;
        this.emailEncrypted = emailEncrypted;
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

    public String getPhoneEncrypted() {
        return phoneEncrypted;
    }

    public String getEmailEncrypted() {
        return emailEncrypted;
    }

    public Role getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }
}
