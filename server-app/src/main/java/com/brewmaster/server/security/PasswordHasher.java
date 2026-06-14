package com.brewmaster.server.security;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class PasswordHasher {
    private static final int DEFAULT_COST = 12;

    public String hash(String rawPassword) {
        requirePassword(rawPassword);
        return BCrypt.withDefaults().hashToString(DEFAULT_COST, rawPassword.toCharArray());
    }

    public boolean verify(String rawPassword, String passwordHash) {
        requirePassword(rawPassword);
        if (passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        return BCrypt.verifyer().verify(rawPassword.toCharArray(), passwordHash).verified;
    }

    private static void requirePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Mật khẩu là bắt buộc.");
        }
    }
}
