package com.brewmaster.server.dao;

import com.brewmaster.server.config.DatabaseConfig;
import com.brewmaster.server.model.Ingredient;
import com.brewmaster.server.model.InventoryLog;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.shared.enums.IngredientStatus;
import com.brewmaster.shared.enums.InventoryMovementType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InventoryDAO {
    private static final String INSERT_INGREDIENT_SQL = """
            INSERT INTO ingredients (ingredient_code, name, unit, quantity_on_hand, low_stock_threshold, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String NEXT_INGREDIENT_CODE_SQL = """
            SELECT COALESCE(MAX(CAST(SUBSTRING(ingredient_code FROM 4) AS INTEGER)), 0) + 1 AS next_number
            FROM ingredients
            WHERE ingredient_code ~ '^ING[0-9]+$'
            """;
    private static final String UPDATE_INGREDIENT_SQL = """
            UPDATE ingredients
            SET name = ?, unit = ?, quantity_on_hand = ?, low_stock_threshold = ?, status = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String DELETE_INGREDIENT_SQL = "DELETE FROM ingredients WHERE id = ?";
    private static final String FIND_BY_ID_SQL = """
            SELECT id, ingredient_code, name, unit, quantity_on_hand, low_stock_threshold, status
            FROM ingredients
            WHERE id = ?
            """;
    private static final String LIST_SQL = """
            SELECT id, ingredient_code, name, unit, quantity_on_hand, low_stock_threshold, status
            FROM ingredients
            ORDER BY ingredient_code, name
            """;
    private static final String LOW_STOCK_SQL = """
            SELECT id, ingredient_code, name, unit, quantity_on_hand, low_stock_threshold, status
            FROM ingredients
            WHERE status = 'ACTIVE' AND quantity_on_hand <= low_stock_threshold
            ORDER BY quantity_on_hand ASC, name
            """;
    private static final String LOGS_SQL = """
            SELECT l.id, l.ingredient_id, i.name AS ingredient_name, l.movement_type,
                   l.quantity_change, l.quantity_after, l.reason, l.created_at
            FROM inventory_logs l
            JOIN ingredients i ON i.id = l.ingredient_id
            ORDER BY l.created_at DESC, l.id DESC
            LIMIT 100
            """;
    private static final String LOCK_INGREDIENT_SQL = """
            SELECT id, ingredient_code, name, unit, quantity_on_hand, low_stock_threshold, status
            FROM ingredients
            WHERE id = ?
            FOR UPDATE
            """;
    private static final String UPDATE_QUANTITY_SQL = """
            UPDATE ingredients
            SET quantity_on_hand = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String INSERT_LOG_SQL = """
            INSERT INTO inventory_logs (ingredient_id, user_id, movement_type, quantity_change, quantity_after, reason)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private final DatabaseConfig databaseConfig;

    public InventoryDAO(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public Ingredient create(Ingredient ingredient) {
        try (Connection connection = openConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(INSERT_INGREDIENT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                bindIngredientFields(statement, nextIngredientCode(connection), ingredient);
                statement.executeUpdate();
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (!generatedKeys.next()) {
                        throw new SQLException("Unable to read created ingredient id");
                    }
                    long ingredientId = generatedKeys.getLong(1);
                    connection.commit();
                    return findById(ingredientId)
                            .orElseThrow(() -> new SQLException("Created ingredient was not found"));
                }
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to create ingredient", exception);
        }
    }

    public Optional<Ingredient> update(Ingredient ingredient) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_INGREDIENT_SQL)) {
            bindIngredientFields(statement, ingredient);
            statement.setLong(6, ingredient.getId());
            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                return Optional.empty();
            }
            return findById(ingredient.getId());
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to update ingredient", exception);
        }
    }

    public boolean delete(long id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_INGREDIENT_SQL)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to delete ingredient", exception);
        }
    }

    public Optional<Ingredient> findById(long id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapIngredient(resultSet));
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load ingredient", exception);
        }
    }

    public List<Ingredient> listAll() {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(LIST_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            return mapIngredients(resultSet);
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to list ingredients", exception);
        }
    }

    public List<Ingredient> lowStock() {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(LOW_STOCK_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            return mapIngredients(resultSet);
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to list low stock ingredients", exception);
        }
    }

    public List<InventoryLog> logs() {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(LOGS_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            List<InventoryLog> logs = new ArrayList<>();
            while (resultSet.next()) {
                logs.add(mapLog(resultSet));
            }
            return logs;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load inventory logs", exception);
        }
    }

    public Ingredient adjustStock(long ingredientId, BigDecimal quantity, InventoryMovementType movementType,
                                  String reason, long userId) {
        try (Connection connection = openConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                Ingredient current = lockIngredient(connection, ingredientId);
                BigDecimal quantityChange = movementType == InventoryMovementType.STOCK_OUT ? quantity.negate() : quantity;
                BigDecimal quantityAfter = current.getQuantityOnHand().add(quantityChange);
                if (quantityAfter.compareTo(BigDecimal.ZERO) < 0) {
                    throw new ValidationException("Stock out quantity cannot exceed current stock");
                }
                updateQuantity(connection, ingredientId, quantityAfter);
                insertLog(connection, ingredientId, userId, movementType, quantityChange, quantityAfter, reason);
                connection.commit();
                return new Ingredient(
                        current.getId(),
                        current.getIngredientCode(),
                        current.getName(),
                        current.getUnit(),
                        quantityAfter,
                        current.getLowStockThreshold(),
                        current.getStatus()
                );
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (ValidationException exception) {
            throw exception;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to adjust stock", exception);
        }
    }

    private Ingredient lockIngredient(Connection connection, long ingredientId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LOCK_INGREDIENT_SQL)) {
            statement.setLong(1, ingredientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new ValidationException("Không tìm thấy nguyên liệu.");
                }
                return mapIngredient(resultSet);
            }
        }
    }

    private void updateQuantity(Connection connection, long ingredientId, BigDecimal quantityAfter) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_QUANTITY_SQL)) {
            statement.setBigDecimal(1, quantityAfter);
            statement.setLong(2, ingredientId);
            statement.executeUpdate();
        }
    }

    private void insertLog(Connection connection, long ingredientId, long userId, InventoryMovementType movementType,
                           BigDecimal quantityChange, BigDecimal quantityAfter, String reason) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_LOG_SQL)) {
            statement.setLong(1, ingredientId);
            statement.setLong(2, userId);
            statement.setString(3, movementType.name());
            statement.setBigDecimal(4, quantityChange);
            statement.setBigDecimal(5, quantityAfter);
            statement.setString(6, reason);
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

    private static void bindIngredientFields(PreparedStatement statement, Ingredient ingredient) throws SQLException {
        statement.setString(1, ingredient.getName());
        statement.setString(2, ingredient.getUnit());
        statement.setBigDecimal(3, ingredient.getQuantityOnHand());
        statement.setBigDecimal(4, ingredient.getLowStockThreshold());
        statement.setString(5, ingredient.getStatus().name());
    }

    private static void bindIngredientFields(PreparedStatement statement, String ingredientCode,
                                             Ingredient ingredient) throws SQLException {
        statement.setString(1, ingredientCode);
        statement.setString(2, ingredient.getName());
        statement.setString(3, ingredient.getUnit());
        statement.setBigDecimal(4, ingredient.getQuantityOnHand());
        statement.setBigDecimal(5, ingredient.getLowStockThreshold());
        statement.setString(6, ingredient.getStatus().name());
    }

    private static String nextIngredientCode(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(NEXT_INGREDIENT_CODE_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return "ING001";
            }
            return "ING" + String.format("%03d", resultSet.getInt("next_number"));
        }
    }

    private static List<Ingredient> mapIngredients(ResultSet resultSet) throws SQLException {
        List<Ingredient> ingredients = new ArrayList<>();
        while (resultSet.next()) {
            ingredients.add(mapIngredient(resultSet));
        }
        return ingredients;
    }

    private static Ingredient mapIngredient(ResultSet resultSet) throws SQLException {
        return new Ingredient(
                resultSet.getLong("id"),
                resultSet.getString("ingredient_code"),
                resultSet.getString("name"),
                resultSet.getString("unit"),
                resultSet.getBigDecimal("quantity_on_hand"),
                resultSet.getBigDecimal("low_stock_threshold"),
                IngredientStatus.valueOf(resultSet.getString("status"))
        );
    }

    private static InventoryLog mapLog(ResultSet resultSet) throws SQLException {
        return new InventoryLog(
                resultSet.getLong("id"),
                resultSet.getLong("ingredient_id"),
                resultSet.getString("ingredient_name"),
                InventoryMovementType.valueOf(resultSet.getString("movement_type")),
                resultSet.getBigDecimal("quantity_change"),
                resultSet.getBigDecimal("quantity_after"),
                resultSet.getString("reason"),
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
