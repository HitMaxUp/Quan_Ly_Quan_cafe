package com.brewmaster.shared.dto.response;

import com.brewmaster.shared.enums.Role;

import java.io.Serializable;
import java.util.List;

public class LoginResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private String authToken;
    private long userId;
    private String username;
    private Role role;
    private List<String> permissions;

    public LoginResponse() {
    }

    public LoginResponse(String authToken, String username, Role role) {
        this(authToken, 0L, username, role, List.of());
    }

    public LoginResponse(String authToken, long userId, String username, Role role, List<String> permissions) {
        this.authToken = authToken;
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.permissions = permissions == null ? List.of() : List.copyOf(permissions);
    }

    public String getAuthToken() {
        return authToken;
    }

    public long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public List<String> getPermissions() {
        return permissions;
    }
}
