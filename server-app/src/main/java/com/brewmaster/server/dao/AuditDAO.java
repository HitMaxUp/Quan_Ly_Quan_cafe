package com.brewmaster.server.dao;

import com.brewmaster.server.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class AuditDAO {
    private static final String INSERT_AUDIT_SQL = """
            INSERT INTO audit_logs (user_id, action, entity_type, entity_id, result, details)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private final DatabaseConfig databaseConfig;

    public AuditDAO(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public void record(Long userId, String action, String entityType, Long entityId, String result, String details) {
        try (Connection connection = openConnection()) {
            record(connection, userId, action, entityType, entityId, result, details);
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to write audit log", exception);
        }
    }

    public void record(Connection connection, Long userId, String action, String entityType, Long entityId,
                       String result, String details) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_AUDIT_SQL)) {
            setNullableLong(statement, 1, userId);
            statement.setString(2, action);
            statement.setString(3, entityType);
            setNullableLong(statement, 4, entityId);
            statement.setString(5, result);
            statement.setString(6, details);
            statement.executeUpdate();
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword()
        );
    }

    private static void setNullableLong(PreparedStatement statement, int index, Long value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.BIGINT);
        } else {
            statement.setLong(index, value);
        }
    }
}
