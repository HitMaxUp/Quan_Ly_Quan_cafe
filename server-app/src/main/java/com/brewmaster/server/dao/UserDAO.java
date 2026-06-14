package com.brewmaster.server.dao;

import com.brewmaster.server.config.DatabaseConfig;
import com.brewmaster.server.model.User;
import com.brewmaster.shared.enums.Role;
import com.brewmaster.shared.enums.UserStatus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

public class UserDAO {
    private static final String FIND_BY_USERNAME_SQL = """
            SELECT id, username, password_hash, role, status, failed_login_attempts, locked_until
            FROM users
            WHERE username = ?
            """;

    private static final String RECORD_FAILED_LOGIN_SQL = """
            UPDATE users
            SET failed_login_attempts = ?, locked_until = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

    private static final String RESET_LOGIN_FAILURES_SQL = """
            UPDATE users
            SET failed_login_attempts = 0, locked_until = NULL, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
              AND (failed_login_attempts <> 0 OR locked_until IS NOT NULL)
            """;

    private static final String UPDATE_PASSWORD_SQL = """
            UPDATE users
            SET password_hash = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

    private final DatabaseConfig databaseConfig;

    public UserDAO(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public Optional<User> findByUsername(String username) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_USERNAME_SQL)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapUser(resultSet));
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load user", exception);
        }
    }

    public void recordFailedLogin(long userId, int failedAttempts, LocalDateTime lockedUntil) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(RECORD_FAILED_LOGIN_SQL)) {
            statement.setInt(1, failedAttempts);
            if (lockedUntil == null) {
                statement.setNull(2, java.sql.Types.TIMESTAMP);
            } else {
                statement.setTimestamp(2, Timestamp.valueOf(lockedUntil));
            }
            statement.setLong(3, userId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to update login failure state", exception);
        }
    }

    public void resetLoginFailures(long userId) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(RESET_LOGIN_FAILURES_SQL)) {
            statement.setLong(1, userId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to reset login failure state", exception);
        }
    }

    public void updatePasswordHash(long userId, String passwordHash) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_PASSWORD_SQL)) {
            statement.setString(1, passwordHash);
            statement.setLong(2, userId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to update password", exception);
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword()
        );
    }

    private static User mapUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getLong("id"),
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                Role.valueOf(resultSet.getString("role")),
                UserStatus.valueOf(resultSet.getString("status")),
                resultSet.getInt("failed_login_attempts"),
                resultSet.getTimestamp("locked_until") == null
                        ? null
                        : resultSet.getTimestamp("locked_until").toLocalDateTime()
        );
    }
}
