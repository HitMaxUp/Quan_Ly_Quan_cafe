package com.brewmaster.server.dao;

import com.brewmaster.server.config.DatabaseConfig;
import com.brewmaster.server.model.NewOrder;
import com.brewmaster.server.model.NewOrderItem;
import com.brewmaster.server.model.Order;
import com.brewmaster.server.model.OrderItem;
import com.brewmaster.server.service.ValidationException;
import com.brewmaster.shared.enums.MenuItemStatus;
import com.brewmaster.shared.enums.OrderStatus;
import com.brewmaster.shared.enums.OrderType;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO {
    private static final String LOCK_TABLE_SQL = """
            SELECT id, table_name
            FROM cafe_tables
            WHERE id = ?
            FOR UPDATE
            """;
    private static final String FIND_MENU_ITEM_SQL = """
            SELECT id, name, price, status
            FROM menu_items
            WHERE id = ?
            """;
    private static final String INSERT_ORDER_SQL = """
            INSERT INTO orders (order_type, pickup_number, table_id, user_id, cashier_id, status, payment_status, total_amount)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String NEXT_PICKUP_NUMBER_SQL = """
            SELECT COALESCE(MAX(CAST(SUBSTRING(pickup_number FROM 2) AS INTEGER)), 0) + 1 AS next_number
            FROM orders
            WHERE pickup_number ~ '^P[0-9]+$'
              AND created_at::DATE = CURRENT_DATE
            """;
    private static final String INSERT_ORDER_ITEM_SQL = """
            INSERT INTO order_items (order_id, menu_item_id, item_name, quantity, unit_price, line_total)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String FIND_OPEN_ORDER_SQL = """
            SELECT id, total_amount, created_at
            FROM orders
            WHERE table_id = ? AND status = 'OPEN'
            ORDER BY created_at DESC, id DESC
            LIMIT 1
            FOR UPDATE
            """;
    private static final String FIND_OPEN_ORDER_BY_TABLE_SQL = """
            SELECT o.id, o.order_type, o.pickup_number, o.table_id, t.table_name, o.status, o.payment_status, o.total_amount, o.created_at
            FROM orders o
            JOIN cafe_tables t ON t.id = o.table_id
            WHERE o.table_id = ? AND o.status = 'OPEN'
            ORDER BY o.created_at DESC, o.id DESC
            LIMIT 1
            """;
    private static final String FIND_ORDER_ITEM_SQL = """
            SELECT id, quantity
            FROM order_items
            WHERE order_id = ? AND menu_item_id = ? AND unit_price = ?
            LIMIT 1
            """;
    private static final String UPDATE_ORDER_ITEM_SQL = """
            UPDATE order_items
            SET quantity = ?, line_total = ?
            WHERE id = ?
            """;
    private static final String UPDATE_ORDER_TOTAL_SQL = """
            UPDATE orders
            SET total_amount = total_amount + ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
    private static final String LOAD_ORDER_ITEMS_SQL = """
            SELECT menu_item_id, item_name, quantity, unit_price, line_total
            FROM order_items
            WHERE order_id = ?
            ORDER BY id
            """;
    private final DatabaseConfig databaseConfig;

    public OrderDAO(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public Order create(NewOrder newOrder) {
        try (Connection connection = openConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                LockedTable lockedTable = newOrder.getOrderType() == OrderType.TABLE_SERVICE
                        ? lockTable(connection, requireTableId(newOrder.getTableId()))
                        : null;
                List<OrderItem> orderItems = buildOrderItems(connection, newOrder.getItems());
                BigDecimal addedAmount = orderItems.stream()
                        .map(OrderItem::getLineTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                OpenOrder openOrder = newOrder.getOrderType() == OrderType.TABLE_SERVICE
                        ? findOpenOrder(connection, requireTableId(newOrder.getTableId()))
                        : null;
                long orderId;
                BigDecimal totalAmount;
                LocalDateTime createdAt;
                List<OrderItem> savedItems;
                String pickupNumber;
                if (openOrder == null) {
                    pickupNumber = newOrder.getOrderType() == OrderType.TABLE_SERVICE ? null : nextPickupNumber(connection);
                    orderId = insertOrder(connection, newOrder, pickupNumber, addedAmount);
                    insertOrMergeOrderItems(connection, orderId, orderItems);
                    totalAmount = addedAmount;
                    createdAt = LocalDateTime.now();
                } else {
                    orderId = openOrder.id();
                    pickupNumber = openOrder.pickupNumber();
                    insertOrMergeOrderItems(connection, orderId, orderItems);
                    updateOrderTotal(connection, orderId, addedAmount);
                    totalAmount = openOrder.totalAmount().add(addedAmount);
                    createdAt = openOrder.createdAt();
                }
                savedItems = loadOrderItems(connection, orderId);
                connection.commit();

                return new Order(orderId, newOrder.getOrderType(), pickupNumber, newOrder.getTableId(),
                        lockedTable == null ? null : lockedTable.tableName(), OrderStatus.OPEN, PaymentStatus.UNPAID,
                        totalAmount, createdAt, savedItems);
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (ValidationException exception) {
            throw exception;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to create order", exception);
        }
    }

    public Order findOpenByTable(long tableId) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_OPEN_ORDER_BY_TABLE_SQL)) {
            statement.setLong(1, tableId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                long orderId = resultSet.getLong("id");
                return new Order(
                        orderId,
                        OrderType.valueOf(resultSet.getString("order_type")),
                        resultSet.getString("pickup_number"),
                        resultSet.getLong("table_id"),
                        resultSet.getString("table_name"),
                        OrderStatus.valueOf(resultSet.getString("status")),
                        PaymentStatus.valueOf(resultSet.getString("payment_status")),
                        resultSet.getBigDecimal("total_amount"),
                        resultSet.getObject("created_at", LocalDateTime.class),
                        loadOrderItems(connection, orderId)
                );
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to load open order by table", exception);
        }
    }

    private LockedTable lockTable(Connection connection, long tableId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LOCK_TABLE_SQL)) {
            statement.setLong(1, tableId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new ValidationException("Không tìm thấy điểm giao đã chọn.");
                }
                return new LockedTable(
                        resultSet.getLong("id"),
                        resultSet.getString("table_name")
                );
            }
        }
    }

    private List<OrderItem> buildOrderItems(Connection connection, List<NewOrderItem> requestedItems) throws SQLException {
        Map<Long, Integer> quantityByMenuItem = new HashMap<>();
        for (NewOrderItem item : requestedItems) {
            quantityByMenuItem.merge(item.getMenuItemId(), item.getQuantity(), Integer::sum);
        }

        List<OrderItem> orderItems = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : quantityByMenuItem.entrySet()) {
            MenuSnapshot menuItem = loadMenuItem(connection, entry.getKey());
            if (menuItem.status() != MenuItemStatus.ACTIVE) {
                throw new ValidationException("Món đang ngừng bán: " + menuItem.name());
            }
            BigDecimal lineTotal = menuItem.price().multiply(BigDecimal.valueOf(entry.getValue()));
            orderItems.add(new OrderItem(menuItem.id(), menuItem.name(), entry.getValue(), menuItem.price(), lineTotal));
        }
        return orderItems;
    }

    private MenuSnapshot loadMenuItem(Connection connection, long menuItemId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_MENU_ITEM_SQL)) {
            statement.setLong(1, menuItemId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new ValidationException("Không tìm thấy món.");
                }
                return new MenuSnapshot(
                        resultSet.getLong("id"),
                        resultSet.getString("name"),
                        resultSet.getBigDecimal("price"),
                        MenuItemStatus.valueOf(resultSet.getString("status"))
                );
            }
        }
    }

    private long insertOrder(Connection connection, NewOrder newOrder, String pickupNumber, BigDecimal totalAmount) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_ORDER_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, newOrder.getOrderType().name());
            statement.setString(2, pickupNumber);
            if (newOrder.getTableId() == null) {
                statement.setNull(3, java.sql.Types.BIGINT);
            } else {
                statement.setLong(3, newOrder.getTableId());
            }
            statement.setLong(4, newOrder.getUserId());
            statement.setLong(5, newOrder.getUserId());
            statement.setString(6, OrderStatus.OPEN.name());
            statement.setString(7, PaymentStatus.UNPAID.name());
            statement.setBigDecimal(8, totalAmount);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Unable to read created order id");
                }
                return generatedKeys.getLong(1);
            }
        }
    }

    private OpenOrder findOpenOrder(Connection connection, long tableId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_OPEN_ORDER_SQL)) {
            statement.setLong(1, tableId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new OpenOrder(
                        resultSet.getLong("id"),
                        resultSet.getBigDecimal("total_amount"),
                        resultSet.getObject("created_at", LocalDateTime.class),
                        null
                );
            }
        }
    }

    private String nextPickupNumber(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(NEXT_PICKUP_NUMBER_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return "P001";
            }
            return "P" + String.format("%03d", resultSet.getInt("next_number"));
        }
    }

    private static long requireTableId(Long tableId) {
        if (tableId == null || tableId <= 0) {
            throw new ValidationException("Vui lòng chọn bàn cho đơn phục vụ tại bàn.");
        }
        return tableId;
    }

    private void insertOrMergeOrderItems(Connection connection, long orderId, List<OrderItem> orderItems) throws SQLException {
        for (OrderItem item : orderItems) {
            ExistingOrderItem existingItem = findOrderItem(connection, orderId, item);
            if (existingItem == null) {
                insertOrderItems(connection, orderId, List.of(item));
            } else {
                int quantity = existingItem.quantity() + item.getQuantity();
                BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
                updateOrderItem(connection, existingItem.id(), quantity, lineTotal);
            }
        }
    }

    private ExistingOrderItem findOrderItem(Connection connection, long orderId, OrderItem item) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_ORDER_ITEM_SQL)) {
            statement.setLong(1, orderId);
            statement.setLong(2, item.getMenuItemId());
            statement.setBigDecimal(3, item.getUnitPrice());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new ExistingOrderItem(resultSet.getLong("id"), resultSet.getInt("quantity"));
            }
        }
    }

    private void updateOrderItem(Connection connection, long orderItemId, int quantity, BigDecimal lineTotal) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_ORDER_ITEM_SQL)) {
            statement.setInt(1, quantity);
            statement.setBigDecimal(2, lineTotal);
            statement.setLong(3, orderItemId);
            statement.executeUpdate();
        }
    }

    private void updateOrderTotal(Connection connection, long orderId, BigDecimal addedAmount) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_ORDER_TOTAL_SQL)) {
            statement.setBigDecimal(1, addedAmount);
            statement.setLong(2, orderId);
            statement.executeUpdate();
        }
    }

    private void insertOrderItems(Connection connection, long orderId, List<OrderItem> orderItems) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_ORDER_ITEM_SQL)) {
            for (OrderItem item : orderItems) {
                statement.setLong(1, orderId);
                statement.setLong(2, item.getMenuItemId());
                statement.setString(3, item.getItemName());
                statement.setInt(4, item.getQuantity());
                statement.setBigDecimal(5, item.getUnitPrice());
                statement.setBigDecimal(6, item.getLineTotal());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private List<OrderItem> loadOrderItems(Connection connection, long orderId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LOAD_ORDER_ITEMS_SQL)) {
            statement.setLong(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<OrderItem> orderItems = new ArrayList<>();
                while (resultSet.next()) {
                    orderItems.add(new OrderItem(
                            resultSet.getLong("menu_item_id"),
                            resultSet.getString("item_name"),
                            resultSet.getInt("quantity"),
                            resultSet.getBigDecimal("unit_price"),
                            resultSet.getBigDecimal("line_total")
                    ));
                }
                return orderItems;
            }
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword()
        );
    }

    private record LockedTable(long id, String tableName) {
    }

    private record OpenOrder(long id, BigDecimal totalAmount, LocalDateTime createdAt, String pickupNumber) {
    }

    private record ExistingOrderItem(long id, int quantity) {
    }

    private record MenuSnapshot(long id, String name, BigDecimal price, MenuItemStatus status) {
    }
}
