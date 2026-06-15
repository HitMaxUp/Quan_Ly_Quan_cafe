package com.brewmaster.server.dao;

import com.brewmaster.server.config.DatabaseConfig;
import com.brewmaster.server.model.NewPayment;
import com.brewmaster.server.model.Payment;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.shared.enums.OrderStatus;
import com.brewmaster.shared.enums.PaymentMethod;
import com.brewmaster.shared.enums.PaymentStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PaymentDAO {
    private static final String LOCK_ORDER_SQL = """
            SELECT id, table_id, status, payment_status, total_amount
            FROM orders
            WHERE id = ?
            FOR UPDATE
            """;
    private static final String LOAD_ORDER_ITEMS_SQL = """
            SELECT menu_item_id, quantity
            FROM order_items
            WHERE order_id = ?
            """;
    private static final String LOAD_RECIPE_SQL = """
            SELECT ingredient_id, quantity_required
            FROM menu_item_ingredients
            WHERE menu_item_id = ?
            """;
    private static final String LOCK_INGREDIENT_SQL = """
            SELECT id, quantity_on_hand
            FROM ingredients
            WHERE id = ? AND status = 'ACTIVE'
            FOR UPDATE
            """;
    private static final String UPDATE_INGREDIENT_SQL = """
            UPDATE ingredients
            SET quantity_on_hand = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String INSERT_INVENTORY_LOG_SQL = """
            INSERT INTO inventory_logs (ingredient_id, user_id, order_id, movement_type, quantity_change, quantity_after, reason)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_PAYMENT_SQL = """
            INSERT INTO payments (order_id, user_id, payment_method, status, amount, change_amount, simulated_card_reference)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String UPDATE_ORDER_PAID_SQL = """
            UPDATE orders
            SET status = ?, payment_status = ?, payment_method = ?, paid_at = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String PAYMENT_HISTORY_SQL = """
            SELECT id, order_id, payment_method, status, amount, change_amount, paid_at
            FROM payments
            ORDER BY paid_at DESC, id DESC
            LIMIT 100
            """;
    private static final String PAYMENT_HISTORY_FOR_USER_TODAY_SQL = """
            SELECT id, order_id, payment_method, status, amount, change_amount, paid_at
            FROM payments
            WHERE user_id = ?
              AND paid_at::date = CURRENT_DATE
            ORDER BY paid_at DESC, id DESC
            LIMIT 100
            """;

    private final DatabaseConfig databaseConfig;
    private final AuditDAO auditDAO;

    public PaymentDAO(DatabaseConfig databaseConfig, AuditDAO auditDAO) {
        this.databaseConfig = databaseConfig;
        this.auditDAO = auditDAO;
    }

    public Payment process(NewPayment newPayment) {
        try (Connection connection = openConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                LockedOrder order = lockOrder(connection, newPayment.getOrderId());
                if (order.status() != OrderStatus.OPEN || order.paymentStatus() != PaymentStatus.UNPAID) {
                    throw new ValidationException("Đơn hàng không ở trạng thái chờ thanh toán.");
                }
                BigDecimal changeAmount = calculateChange(newPayment, order.totalAmount());
                long paymentId = insertPayment(connection, newPayment, order.totalAmount(), changeAmount);
                deductInventoryIfConfigured(connection, newPayment, order.id());
                markOrderPaid(connection, order.id(), newPayment.getPaymentMethod());
                auditDAO.record(connection, newPayment.getUserId(), "PAYMENT", "ORDER", order.id(), "SUCCESS",
                        "Payment completed by " + newPayment.getPaymentMethod());
                connection.commit();
                return new Payment(paymentId, order.id(), newPayment.getPaymentMethod(), PaymentStatus.PAID,
                        order.totalAmount(), changeAmount, LocalDateTime.now());
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (ValidationException exception) {
            throw exception;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to process payment", exception);
        }
    }

    public List<Payment> history() {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(PAYMENT_HISTORY_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            List<Payment> payments = new ArrayList<>();
            while (resultSet.next()) {
                payments.add(mapPayment(resultSet));
            }
            return payments;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load payment history", exception);
        }
    }

    public List<Payment> historyForUserToday(long userId) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(PAYMENT_HISTORY_FOR_USER_TODAY_SQL)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Payment> payments = new ArrayList<>();
                while (resultSet.next()) {
                    payments.add(mapPayment(resultSet));
                }
                return payments;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load user payment history", exception);
        }
    }

    private LockedOrder lockOrder(Connection connection, long orderId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LOCK_ORDER_SQL)) {
            statement.setLong(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new ValidationException("Không tìm thấy mã giao.");
                }
                return new LockedOrder(
                        resultSet.getLong("id"),
                        resultSet.getLong("table_id"),
                        OrderStatus.valueOf(resultSet.getString("status")),
                        PaymentStatus.valueOf(resultSet.getString("payment_status")),
                        resultSet.getBigDecimal("total_amount")
                );
            }
        }
    }

    private BigDecimal calculateChange(NewPayment payment, BigDecimal totalAmount) {
        if (payment.getPaymentMethod() == PaymentMethod.CARD
                || payment.getPaymentMethod() == PaymentMethod.BANK_TRANSFER) {
            return BigDecimal.ZERO;
        }
        if (payment.getAmountReceived().compareTo(totalAmount) < 0) {
            throw new ValidationException("Tiền khách đưa phải lớn hơn hoặc bằng tổng tiền đơn.");
        }
        return payment.getAmountReceived().subtract(totalAmount);
    }

    private long insertPayment(Connection connection, NewPayment payment, BigDecimal totalAmount, BigDecimal changeAmount) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_PAYMENT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, payment.getOrderId());
            statement.setLong(2, payment.getUserId());
            statement.setString(3, payment.getPaymentMethod().name());
            statement.setString(4, PaymentStatus.PAID.name());
            statement.setBigDecimal(5, totalAmount);
            statement.setBigDecimal(6, changeAmount);
            statement.setString(7, externalReference(payment.getPaymentMethod()));
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Unable to read created payment id");
                }
                return generatedKeys.getLong(1);
            }
        }
    }

    private String externalReference(PaymentMethod paymentMethod) {
        if (paymentMethod == PaymentMethod.CARD) {
            return "CARD-SIM-" + UUID.randomUUID();
        }
        if (paymentMethod == PaymentMethod.BANK_TRANSFER) {
            return "QR-SIM-" + UUID.randomUUID();
        }
        return null;
    }

    private void deductInventoryIfConfigured(Connection connection, NewPayment payment, long orderId) throws SQLException {
        try (PreparedStatement itemsStatement = connection.prepareStatement(LOAD_ORDER_ITEMS_SQL)) {
            itemsStatement.setLong(1, orderId);
            try (ResultSet itemRows = itemsStatement.executeQuery()) {
                while (itemRows.next()) {
                    long menuItemId = itemRows.getLong("menu_item_id");
                    int soldQuantity = itemRows.getInt("quantity");
                    deductRecipeForMenuItem(connection, payment, orderId, menuItemId, soldQuantity);
                }
            }
        }
    }

    private void deductRecipeForMenuItem(Connection connection, NewPayment payment, long orderId, long menuItemId, int soldQuantity) throws SQLException {
        try (PreparedStatement recipeStatement = connection.prepareStatement(LOAD_RECIPE_SQL)) {
            recipeStatement.setLong(1, menuItemId);
            try (ResultSet recipeRows = recipeStatement.executeQuery()) {
                while (recipeRows.next()) {
                    long ingredientId = recipeRows.getLong("ingredient_id");
                    BigDecimal required = recipeRows.getBigDecimal("quantity_required").multiply(BigDecimal.valueOf(soldQuantity));
                    BigDecimal quantityAfter = deductIngredient(connection, ingredientId, required);
                    insertInventoryLog(connection, ingredientId, payment.getUserId(), orderId, required.negate(), quantityAfter);
                }
            }
        }
    }

    private BigDecimal deductIngredient(Connection connection, long ingredientId, BigDecimal required) throws SQLException {
        try (PreparedStatement lockStatement = connection.prepareStatement(LOCK_INGREDIENT_SQL)) {
            lockStatement.setLong(1, ingredientId);
            try (ResultSet resultSet = lockStatement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new ValidationException("Không tìm thấy nguyên liệu hoặc nguyên liệu không hoạt động.");
                }
                BigDecimal currentQuantity = resultSet.getBigDecimal("quantity_on_hand");
                if (currentQuantity.compareTo(required) < 0) {
                    throw new ValidationException("Không đủ tồn kho để hoàn tất thanh toán.");
                }
                BigDecimal quantityAfter = currentQuantity.subtract(required);
                try (PreparedStatement updateStatement = connection.prepareStatement(UPDATE_INGREDIENT_SQL)) {
                    updateStatement.setBigDecimal(1, quantityAfter);
                    updateStatement.setLong(2, ingredientId);
                    updateStatement.executeUpdate();
                }
                return quantityAfter;
            }
        }
    }

    private void insertInventoryLog(Connection connection, long ingredientId, long userId, long orderId,
                                    BigDecimal quantityChange, BigDecimal quantityAfter) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_INVENTORY_LOG_SQL)) {
            statement.setLong(1, ingredientId);
            statement.setLong(2, userId);
            statement.setLong(3, orderId);
            statement.setString(4, "SALE_DEDUCTION");
            statement.setBigDecimal(5, quantityChange);
            statement.setBigDecimal(6, quantityAfter);
            statement.setString(7, "Trừ kho sau khi thanh toán");
            statement.executeUpdate();
        }
    }

    private void markOrderPaid(Connection connection, long orderId, PaymentMethod method) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_ORDER_PAID_SQL)) {
            statement.setString(1, OrderStatus.PAID.name());
            statement.setString(2, PaymentStatus.PAID.name());
            statement.setString(3, method.name());
            statement.setLong(4, orderId);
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

    private static Payment mapPayment(ResultSet resultSet) throws SQLException {
        return new Payment(
                resultSet.getLong("id"),
                resultSet.getLong("order_id"),
                PaymentMethod.valueOf(resultSet.getString("payment_method")),
                PaymentStatus.valueOf(resultSet.getString("status")),
                resultSet.getBigDecimal("amount"),
                resultSet.getBigDecimal("change_amount"),
                resultSet.getTimestamp("paid_at").toLocalDateTime()
        );
    }

    private record LockedOrder(long id, long tableId, OrderStatus status, PaymentStatus paymentStatus, BigDecimal totalAmount) {
    }
}
