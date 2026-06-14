package com.brewmaster.server.model;

import com.brewmaster.shared.enums.Role;

import java.time.Instant;
import java.util.List;

public class UserSession {
    private final String token;
    private final long userId;
    private final String username;
    private final Role role;
    private final List<String> permissions;
    private final Instant expiresAt;

    public UserSession(String token, long userId, String username, Role role, List<String> permissions, Instant expiresAt) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.permissions = List.copyOf(permissions);
        this.expiresAt = expiresAt;
    }

    public String getToken() {
        return token;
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

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}
