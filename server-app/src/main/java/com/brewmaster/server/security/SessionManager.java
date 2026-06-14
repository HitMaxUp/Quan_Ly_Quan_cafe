package com.brewmaster.server.security;

import com.brewmaster.server.model.User;
import com.brewmaster.server.model.UserSession;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class SessionManager {
    private static final int TOKEN_BYTES = 32;

    private final SecureRandom secureRandom = new SecureRandom();
    private final ConcurrentMap<String, UserSession> sessions = new ConcurrentHashMap<>();
    private final Duration ttl;

    public SessionManager() {
        this(Duration.ofHours(8));
    }

    public SessionManager(Duration ttl) {
        this.ttl = ttl;
    }

    public UserSession createSession(User user, List<String> permissions) {
        String token = generateToken();
        UserSession session = new UserSession(
                token,
                user.getId(),
                user.getUsername(),
                user.getRole(),
                permissions,
                Instant.now().plus(ttl)
        );
        sessions.put(token, session);
        return session;
    }

    public Optional<UserSession> resolve(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        UserSession session = sessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (session.isExpired()) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(session);
    }

    public void invalidate(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
