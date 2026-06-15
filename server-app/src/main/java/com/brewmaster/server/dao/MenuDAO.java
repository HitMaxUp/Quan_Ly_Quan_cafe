package com.brewmaster.server.dao;

import com.brewmaster.server.config.DatabaseConfig;
import com.brewmaster.server.model.MenuItem;
import com.brewmaster.shared.enums.MenuItemStatus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MenuDAO {
    private static final String INSERT_SQL = """
            INSERT INTO menu_items (code, name, category, price, description, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String UPDATE_SQL = """
            UPDATE menu_items
            SET code = ?, name = ?, category = ?, price = ?, description = ?, status = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String DEACTIVATE_SQL = """
            UPDATE menu_items
            SET status = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String FIND_BY_ID_SQL = """
            SELECT id, code, name, category, price, description, status
            FROM menu_items
            WHERE id = ?
            """;
    private static final String LIST_SQL = """
            SELECT id, code, name, category, price, description, status
            FROM menu_items
            WHERE status = 'ACTIVE'
            ORDER BY category, code, name
            """;
    private static final String SEARCH_SQL = """
            SELECT id, code, name, category, price, description, status
            FROM menu_items
            WHERE status = 'ACTIVE'
              AND (LOWER(code) LIKE LOWER(?) OR LOWER(name) LIKE LOWER(?) OR LOWER(category) LIKE LOWER(?))
            ORDER BY category, code, name
            """;

    private final DatabaseConfig databaseConfig;

    public MenuDAO(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public MenuItem create(MenuItem menuItem) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            bindMenuFields(statement, menuItem);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Unable to read created menu item id");
                }
                return findById(generatedKeys.getLong(1))
                        .orElseThrow(() -> new SQLException("Created menu item was not found"));
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to create menu item", exception);
        }
    }

    public Optional<MenuItem> update(MenuItem menuItem) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            bindMenuFields(statement, menuItem);
            statement.setLong(7, menuItem.getId());
            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                return Optional.empty();
            }
            return findById(menuItem.getId());
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to update menu item", exception);
        }
    }

    public boolean deactivate(long id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(DEACTIVATE_SQL)) {
            statement.setString(1, MenuItemStatus.INACTIVE.name());
            statement.setLong(2, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to deactivate menu item", exception);
        }
    }

    public Optional<MenuItem> findById(long id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapMenuItem(resultSet));
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load menu item", exception);
        }
    }

    public List<MenuItem> listAll() {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(LIST_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            return mapMenuItems(resultSet);
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to list menu items", exception);
        }
    }

    public List<MenuItem> search(String keyword) {
        String pattern = "%" + keyword + "%";
        try (Connection connection = openConnection();
            PreparedStatement statement = connection.prepareStatement(SEARCH_SQL)) {
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapMenuItems(resultSet);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to search menu items", exception);
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword()
        );
    }

    private static void bindMenuFields(PreparedStatement statement, MenuItem menuItem) throws SQLException {
        statement.setString(1, menuItem.getCode());
        statement.setString(2, menuItem.getName());
        statement.setString(3, menuItem.getCategory());
        statement.setBigDecimal(4, menuItem.getPrice());
        statement.setString(5, menuItem.getDescription());
        statement.setString(6, menuItem.getStatus().name());
    }

    private static List<MenuItem> mapMenuItems(ResultSet resultSet) throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        while (resultSet.next()) {
            items.add(mapMenuItem(resultSet));
        }
        return items;
    }

    private static MenuItem mapMenuItem(ResultSet resultSet) throws SQLException {
        return new MenuItem(
                resultSet.getLong("id"),
                resultSet.getString("code"),
                resultSet.getString("name"),
                resultSet.getString("category"),
                resultSet.getBigDecimal("price"),
                resultSet.getString("description"),
                MenuItemStatus.valueOf(resultSet.getString("status"))
        );
    }
}
