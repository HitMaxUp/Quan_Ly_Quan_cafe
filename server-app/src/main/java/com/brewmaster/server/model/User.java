package com.brewmaster.server.model;

import com.brewmaster.shared.enums.Role;
import com.brewmaster.shared.enums.UserStatus;

import java.time.LocalDateTime;

public class User {
    private final long id;
    private final String username;
    private final String passwordHash;
    private final Role role;
    private final UserStatus status;
    private final int failedLoginAttempts;
    private final LocalDateTime lockedUntil;

    public User(long id, String username, String passwordHash, Role role, UserStatus status) {
        this(id, username, passwordHash, role, status, 0, null);
    }

    public User(long id, String username, String passwordHash, Role role, UserStatus status,
                int failedLoginAttempts, LocalDateTime lockedUntil) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
        this.failedLoginAttempts = failedLoginAttempts;
        this.lockedUntil = lockedUntil;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }
}
