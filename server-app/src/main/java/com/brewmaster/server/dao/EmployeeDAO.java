package com.brewmaster.server.dao;

import com.brewmaster.server.config.DatabaseConfig;
import com.brewmaster.server.model.Employee;
import com.brewmaster.shared.enums.Role;
import com.brewmaster.shared.enums.UserStatus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmployeeDAO {
    private static final String INSERT_USER_SQL = """
            INSERT INTO users (username, password_hash, role, status)
            VALUES (?, ?, ?, ?)
            """;
    private static final String INSERT_EMPLOYEE_SQL = """
            INSERT INTO employees (employee_code, user_id, full_name, phone_encrypted, email_encrypted)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String NEXT_EMPLOYEE_CODE_SQL = """
            SELECT COALESCE(MAX(CAST(SUBSTRING(employee_code FROM 4) AS INTEGER)), 0) + 1 AS next_number
            FROM employees
            WHERE employee_code ~ '^EMP[0-9]+$'
            """;
    private static final String UPDATE_USER_WITH_PASSWORD_SQL = """
            UPDATE users
            SET username = ?, password_hash = ?, role = ?, status = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String UPDATE_USER_WITHOUT_PASSWORD_SQL = """
            UPDATE users
            SET username = ?, role = ?, status = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String UPDATE_EMPLOYEE_SQL = """
            UPDATE employees
            SET full_name = ?, phone_encrypted = ?, email_encrypted = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND user_id = ?
            """;
    private static final String SOFT_DELETE_SQL = """
            UPDATE users
            SET status = 'INACTIVE', updated_at = CURRENT_TIMESTAMP
            WHERE id = (SELECT user_id FROM employees WHERE id = ?)
            """;
    private static final String FIND_BY_ID_SQL = """
            SELECT e.id AS employee_id, e.employee_code, e.user_id, u.username, e.full_name,
                   e.phone_encrypted, e.email_encrypted, u.role, u.status
            FROM employees e
            JOIN users u ON u.id = e.user_id
            WHERE e.id = ?
            """;
    private static final String LIST_SQL = """
            SELECT e.id AS employee_id, e.employee_code, e.user_id, u.username, e.full_name,
                   e.phone_encrypted, e.email_encrypted, u.role, u.status
            FROM employees e
            JOIN users u ON u.id = e.user_id
            ORDER BY e.employee_code, e.full_name, u.username
            """;

    private final DatabaseConfig databaseConfig;

    public EmployeeDAO(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public Employee create(String username, String passwordHash, String fullName, String phoneEncrypted,
                           String emailEncrypted, Role role, UserStatus status) {
        try (Connection connection = openConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                long userId = insertUser(connection, username, passwordHash, role, status);
                long employeeId = insertEmployee(connection, userId, fullName, phoneEncrypted, emailEncrypted);
                connection.commit();
                return findById(employeeId)
                        .orElseThrow(() -> new SQLException("Created employee was not found"));
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to create employee", exception);
        }
    }

    public Optional<Employee> update(long employeeId, long userId, String username, String passwordHash,
                                     String fullName, String phoneEncrypted, String emailEncrypted,
                                     Role role, UserStatus status) {
        try (Connection connection = openConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                int userRows = updateUser(connection, userId, username, passwordHash, role, status);
                int employeeRows = updateEmployee(connection, employeeId, userId, fullName, phoneEncrypted, emailEncrypted);
                if (userRows == 0 || employeeRows == 0) {
                    connection.rollback();
                    return Optional.empty();
                }
                connection.commit();
                return findById(employeeId);
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to update employee", exception);
        }
    }

    public boolean deactivate(long employeeId) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(SOFT_DELETE_SQL)) {
            statement.setLong(1, employeeId);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to deactivate employee", exception);
        }
    }

    public Optional<Employee> findById(long id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapEmployee(resultSet));
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load employee", exception);
        }
    }

    public List<Employee> listAll() {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(LIST_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            List<Employee> employees = new ArrayList<>();
            while (resultSet.next()) {
                employees.add(mapEmployee(resultSet));
            }
            return employees;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to list employees", exception);
        }
    }

    private long insertUser(Connection connection, String username, String passwordHash, Role role, UserStatus status) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_USER_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, role.name());
            statement.setString(4, status.name());
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Unable to read created user id");
                }
                return generatedKeys.getLong(1);
            }
        }
    }

    private long insertEmployee(Connection connection, long userId, String fullName, String phoneEncrypted,
                                String emailEncrypted) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_EMPLOYEE_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, nextEmployeeCode(connection));
            statement.setLong(2, userId);
            statement.setString(3, fullName);
            statement.setString(4, phoneEncrypted);
            statement.setString(5, emailEncrypted);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Unable to read created employee id");
                }
                return generatedKeys.getLong(1);
            }
        }
    }

    private int updateUser(Connection connection, long userId, String username, String passwordHash,
                           Role role, UserStatus status) throws SQLException {
        if (passwordHash == null || passwordHash.isBlank()) {
            try (PreparedStatement statement = connection.prepareStatement(UPDATE_USER_WITHOUT_PASSWORD_SQL)) {
                statement.setString(1, username);
                statement.setString(2, role.name());
                statement.setString(3, status.name());
                statement.setLong(4, userId);
                return statement.executeUpdate();
            }
        }
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_USER_WITH_PASSWORD_SQL)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, role.name());
            statement.setString(4, status.name());
            statement.setLong(5, userId);
            return statement.executeUpdate();
        }
    }

    private int updateEmployee(Connection connection, long employeeId, long userId, String fullName, String phoneEncrypted,
                               String emailEncrypted) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_EMPLOYEE_SQL)) {
            statement.setString(1, fullName);
            statement.setString(2, phoneEncrypted);
            statement.setString(3, emailEncrypted);
            statement.setLong(4, employeeId);
            statement.setLong(5, userId);
            return statement.executeUpdate();
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword()
        );
    }

    private static String nextEmployeeCode(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(NEXT_EMPLOYEE_CODE_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return "EMP001";
            }
            return "EMP" + String.format("%03d", resultSet.getInt("next_number"));
        }
    }

    private static Employee mapEmployee(ResultSet resultSet) throws SQLException {
        return new Employee(
                resultSet.getLong("employee_id"),
                resultSet.getString("employee_code"),
                resultSet.getLong("user_id"),
                resultSet.getString("username"),
                resultSet.getString("full_name"),
                resultSet.getString("phone_encrypted"),
                resultSet.getString("email_encrypted"),
                Role.valueOf(resultSet.getString("role")),
                UserStatus.valueOf(resultSet.getString("status"))
        );
    }
}
