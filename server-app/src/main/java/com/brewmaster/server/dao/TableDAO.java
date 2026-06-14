package com.brewmaster.server.dao;

import com.brewmaster.server.config.DatabaseConfig;
import com.brewmaster.server.model.CafeTable;
import com.brewmaster.shared.enums.TableStatus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TableDAO {
    private static final String INSERT_SQL = """
            INSERT INTO cafe_tables (table_code, table_name, capacity, status)
            VALUES (?, ?, ?, ?)
            """;
    private static final String NEXT_TABLE_CODE_SQL = """
            SELECT COALESCE(MAX(CAST(SUBSTRING(table_code FROM 3) AS INTEGER)), 0) + 1 AS next_number
            FROM cafe_tables
            WHERE table_code ~ '^TB[0-9]+$'
            """;
    private static final String UPDATE_SQL = """
            UPDATE cafe_tables
            SET table_name = ?, capacity = ?, status = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String DELETE_SQL = "DELETE FROM cafe_tables WHERE id = ?";
    private static final String FIND_BY_ID_SQL = """
            SELECT id, table_code, table_name, capacity, status
            FROM cafe_tables
            WHERE id = ?
            """;
    private static final String LIST_SQL = """
            SELECT id, table_code, table_name, capacity, status
            FROM cafe_tables
            ORDER BY table_code, table_name
            """;

    private final DatabaseConfig databaseConfig;

    public TableDAO(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public CafeTable create(CafeTable cafeTable) {
        try (Connection connection = openConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindTableFields(statement, nextTableCode(connection), cafeTable);
                statement.executeUpdate();
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (!generatedKeys.next()) {
                        throw new SQLException("Unable to read created table id");
                    }
                    long id = generatedKeys.getLong(1);
                    connection.commit();
                    return findById(id)
                            .orElseThrow(() -> new SQLException("Created table was not found"));
                }
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to create cafe table", exception);
        }
    }

    public Optional<CafeTable> update(CafeTable cafeTable) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            bindTableFields(statement, cafeTable);
            statement.setLong(4, cafeTable.getId());
            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                return Optional.empty();
            }
            return findById(cafeTable.getId());
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to update cafe table", exception);
        }
    }

    public boolean delete(long id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to delete cafe table", exception);
        }
    }

    public Optional<CafeTable> findById(long id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapCafeTable(resultSet));
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load cafe table", exception);
        }
    }

    public List<CafeTable> listAll() {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(LIST_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            List<CafeTable> tables = new ArrayList<>();
            while (resultSet.next()) {
                tables.add(mapCafeTable(resultSet));
            }
            return tables;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to list cafe tables", exception);
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword()
        );
    }

    private static void bindTableFields(PreparedStatement statement, CafeTable cafeTable) throws SQLException {
        statement.setString(1, cafeTable.getTableName());
        statement.setInt(2, cafeTable.getCapacity());
        statement.setString(3, cafeTable.getStatus().name());
    }

    private static void bindTableFields(PreparedStatement statement, String tableCode, CafeTable cafeTable) throws SQLException {
        statement.setString(1, tableCode);
        statement.setString(2, cafeTable.getTableName());
        statement.setInt(3, cafeTable.getCapacity());
        statement.setString(4, cafeTable.getStatus().name());
    }

    private static String nextTableCode(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(NEXT_TABLE_CODE_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return "TB001";
            }
            return "TB" + String.format("%03d", resultSet.getInt("next_number"));
        }
    }

    private static CafeTable mapCafeTable(ResultSet resultSet) throws SQLException {
        return new CafeTable(
                resultSet.getLong("id"),
                resultSet.getString("table_code"),
                resultSet.getString("table_name"),
                resultSet.getInt("capacity"),
                TableStatus.valueOf(resultSet.getString("status"))
        );
    }
}
