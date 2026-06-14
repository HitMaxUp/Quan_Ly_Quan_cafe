package com.brewmaster.shared.dto.request;

import com.brewmaster.shared.enums.Role;
import com.brewmaster.shared.enums.UserStatus;

import java.io.Serializable;

public class EmployeeRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long employeeId;
    private Long userId;
    private String username;
    private String password;
    private String fullName;
    private String phone;
    private String email;
    private Role role;
    private UserStatus status;

    public EmployeeRequest() {
    }

    public EmployeeRequest(Long employeeId, Long userId, String username, String password, String fullName,
                           String phone, String email, Role role, UserStatus status) {
        this.employeeId = employeeId;
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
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
