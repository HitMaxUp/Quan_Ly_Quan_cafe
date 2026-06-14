package com.brewmaster.server.service;

import com.brewmaster.server.dao.UserDAO;
import com.brewmaster.server.model.User;
import com.brewmaster.server.model.UserSession;
import com.brewmaster.server.security.PasswordHasher;
import com.brewmaster.server.security.RoleValidator;
import com.brewmaster.server.security.SessionManager;
import com.brewmaster.shared.dto.request.LoginRequest;
import com.brewmaster.shared.dto.response.LoginResponse;
import com.brewmaster.shared.enums.UserStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class AuthService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);
    private static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;
    private static final int TEMP_LOCK_SECONDS = 10;

    private final UserDAO userDAO;
    private final PasswordHasher passwordHasher;
    private final SessionManager sessionManager;
    private final RoleValidator roleValidator;
    private final AuditService auditService;

    public AuthService(UserDAO userDAO, PasswordHasher passwordHasher, SessionManager sessionManager,
                       RoleValidator roleValidator, AuditService auditService) {
        this.userDAO = userDAO;
        this.passwordHasher = passwordHasher;
        this.sessionManager = sessionManager;
        this.roleValidator = roleValidator;
        this.auditService = auditService;
    }

    public LoginResponse login(LoginRequest request) {
        validateRequest(request);
        String username = request.getUsername().trim();
        Optional<User> userResult = userDAO.findByUsername(username);
        if (userResult.isEmpty()) {
            auditService.record(null, "LOGIN", "USER", null, AuditService.RESULT_FAILURE,
                    "Invalid login attempt for username=" + username);
            LOGGER.warn("Invalid login attempt for unknown username={}", username);
            throw new AuthenticationException("Invalid username or password");
        }
        User user = userResult.get();

        if (user.getStatus() != UserStatus.ACTIVE) {
            auditService.record(user.getId(), "LOGIN", "USER", user.getId(), AuditService.RESULT_FAILURE,
                    "Inactive account login attempt for username=" + username);
            LOGGER.warn("Inactive account login attempt username={} userId={}", username, user.getId());
            throw new AccountLockedException("Account is not active");
        }
        LocalDateTime now = LocalDateTime.now();
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            auditService.record(user.getId(), "LOGIN", "USER", user.getId(), AuditService.RESULT_FAILURE,
                    "Temporarily locked account login attempt for username=" + username);
            LOGGER.warn("Temporarily locked account login attempt username={} userId={} lockedUntil={}",
                    username, user.getId(), user.getLockedUntil());
            throw new AccountLockedException("Tài khoản đang bị khóa tạm thời. Vui lòng thử lại sau 10 giây.");
        }
        if (!passwordHasher.verify(request.getPassword(), user.getPasswordHash())) {
            int failedAttempts = user.getFailedLoginAttempts() + 1;
            LocalDateTime lockedUntil = failedAttempts >= MAX_FAILED_LOGIN_ATTEMPTS
                    ? now.plusSeconds(TEMP_LOCK_SECONDS)
                    : null;
            userDAO.recordFailedLogin(user.getId(), failedAttempts, lockedUntil);
            auditService.record(user.getId(), "LOGIN", "USER", user.getId(), AuditService.RESULT_FAILURE,
                    "Invalid password for username=" + username + ", failedAttempts=" + failedAttempts);
            LOGGER.warn("Invalid password login attempt username={} userId={} failedAttempts={}",
                    username, user.getId(), failedAttempts);
            if (lockedUntil != null) {
                throw new AccountLockedException("Sai mật khẩu 5 lần. Tài khoản bị khóa tạm thời 10 giây.");
            }
            throw new AuthenticationException("Invalid username or password");
        }

        userDAO.resetLoginFailures(user.getId());
        List<String> permissions = roleValidator.permissionsFor(user.getRole());
        UserSession session = sessionManager.createSession(user, permissions);
        auditService.record(user.getId(), "LOGIN", "USER", user.getId(), AuditService.RESULT_SUCCESS,
                "Login successful for username=" + username);
        LOGGER.info("User logged in username={} userId={} role={}", username, user.getId(), user.getRole());
        return new LoginResponse(session.getToken(), user.getId(), user.getUsername(), user.getRole(), permissions);
    }

    public void logout(String authToken) {
        sessionManager.resolve(authToken).ifPresentOrElse(session -> {
            sessionManager.invalidate(authToken);
            auditService.record(session.getUserId(), "LOGOUT", "USER", session.getUserId(),
                    AuditService.RESULT_SUCCESS, "Logout successful for username=" + session.getUsername());
            LOGGER.info("User logged out username={} userId={}", session.getUsername(), session.getUserId());
        }, () -> {
            sessionManager.invalidate(authToken);
            auditService.record(null, "LOGOUT", "USER", null, AuditService.RESULT_FAILURE,
                    "Logout attempted with missing or expired session");
            LOGGER.warn("Logout attempted with missing or expired session");
        });
    }

    private static void validateRequest(LoginRequest request) {
        if (request == null || isBlank(request.getUsername()) || isBlank(request.getPassword())) {
            throw new ValidationException("Tên đăng nhập và mật khẩu là bắt buộc.");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
