package com.shop.dao;

import com.shop.model.Order;
import com.shop.model.OrderItem;
import com.shop.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * Reads and writes orders, order items and the stock changes that come with an order.
 * Methods that take a {@link Connection} run inside the caller's transaction
 * and do not close the connection.
 */
public class OrderDao {

    /** Inserts an order row. */
    private static final String INSERT_ORDER =
            "INSERT INTO orders (user_id, subtotal, vat_total, shipping_fee, discount, total, coupon_id) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    /** Inserts one order item. */
    private static final String INSERT_ITEM =
            "INSERT INTO order_items (order_id, product_id, quantity, unit_price, vat_rate, product_name) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    /** Decreases stock only if enough is left, so stock can never go negative. */
    private static final String DECREASE_STOCK =
            "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";

    /** Marks a coupon as used only if it belongs to the user and is unused. */
    private static final String USE_COUPON =
            "UPDATE coupons SET used = TRUE WHERE coupon_id = ? AND user_id = ? AND used = FALSE";

    /** Creation time of one order. */
    private static final String SELECT_CREATED_AT =
            "SELECT created_at FROM orders WHERE order_id = ?";

    /** All orders of a user, newest first. */
    private static final String SELECT_ORDERS_OF_USER =
            "SELECT order_id, user_id, subtotal, vat_total, shipping_fee, discount, total, "
            + "coupon_id, created_at FROM orders WHERE user_id = ? "
            + "ORDER BY created_at DESC, order_id DESC";

    /** All order items of a user, with product names. */
    private static final String SELECT_ITEMS_OF_USER =
            "SELECT oi.order_id, oi.product_id, oi.product_name, oi.quantity, oi.unit_price, oi.vat_rate "
            + "FROM order_items oi "
            + "JOIN orders o ON o.order_id = oi.order_id "
            + "WHERE o.user_id = ? ORDER BY oi.order_id, oi.product_id";

    /**
     * Inserts an order row and returns its generated id.
     *
     * @param connection a connection with an open transaction
     * @param order      the order to save; its id is ignored
     * @return the id given to the new order
     * @throws SQLException if the row cannot be inserted
     */
    public int insertOrder(Connection connection, Order order) throws SQLException {
        try (PreparedStatement statement =
                     connection.prepareStatement(INSERT_ORDER, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, order.getUserId());
            statement.setBigDecimal(2, order.getSubtotal());
            statement.setBigDecimal(3, order.getVatTotal());
            statement.setBigDecimal(4, order.getShippingFee());
            statement.setBigDecimal(5, order.getDiscount());
            statement.setBigDecimal(6, order.getTotal());
            if (order.getCouponId() == null) {
                statement.setNull(7, Types.INTEGER);
            } else {
                statement.setInt(7, order.getCouponId());
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return the new order id.");
                }
                return keys.getInt(1);
            }
        }
    }

    /**
     * Inserts one order item.
     *
     * @param connection a connection with an open transaction
     * @param orderId    the order the item belongs to
     * @param item       the item to save
     * @throws SQLException if the row cannot be inserted
     */
    public void insertItem(Connection connection, int orderId, OrderItem item) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_ITEM)) {
            statement.setInt(1, orderId);
            statement.setInt(2, item.getProductId());
            statement.setInt(3, item.getQuantity());
            statement.setBigDecimal(4, item.getUnitPrice());
            statement.setBigDecimal(5, item.getVatRate());
            statement.setString(6, item.getProductName());
            statement.executeUpdate();
        }
    }

    /**
     * Decreases the stock of a product, but only if enough stock is left.
     *
     * @param connection a connection with an open transaction
     * @param productId  the product id
     * @param quantity   how many units to take
     * @return {@code true} if the stock was decreased, {@code false} if there was not enough
     * @throws SQLException if the row cannot be updated
     */
    public boolean decreaseStock(Connection connection, int productId, int quantity)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DECREASE_STOCK)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Marks a coupon as used, but only if it belongs to the user and is still unused.
     *
     * @param connection a connection with an open transaction
     * @param couponId   the coupon id
     * @param userId     the owner of the coupon
     * @return {@code true} if the coupon was marked, {@code false} if it could not be used
     * @throws SQLException if the row cannot be updated
     */
    public boolean markCouponUsed(Connection connection, int couponId, int userId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(USE_COUPON)) {
            statement.setInt(1, couponId);
            statement.setInt(2, userId);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Reads the creation time the database gave to an order.
     *
     * @param connection the connection to use
     * @param orderId    the order id
     * @return the creation time as text, or {@code null} if the order does not exist
     * @throws SQLException if the row cannot be read
     */
    public String findCreatedAt(Connection connection, int orderId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_CREATED_AT)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString("created_at") : null;
            }
        }
    }

    /**
     * Returns all orders of a user with their items, newest first.
     *
     * @param userId the user id
     * @return the orders of the user
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Order> findByUser(int userId) throws SQLException {
        LinkedHashMap<Integer, Order> orders = new LinkedHashMap<>();
        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(SELECT_ORDERS_OF_USER)) {
                statement.setInt(1, userId);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        int couponId = rs.getInt("coupon_id");
                        Integer coupon = rs.wasNull() ? null : couponId;
                        Order order = new Order(rs.getInt("order_id"), rs.getInt("user_id"),
                                rs.getBigDecimal("subtotal"), rs.getBigDecimal("vat_total"),
                                rs.getBigDecimal("shipping_fee"), rs.getBigDecimal("discount"),
                                rs.getBigDecimal("total"), coupon, rs.getString("created_at"));
                        orders.put(order.getOrderId(), order);
                    }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(SELECT_ITEMS_OF_USER)) {
                statement.setInt(1, userId);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        Order order = orders.get(rs.getInt("order_id"));
                        if (order != null) {
                            order.addItem(new OrderItem(rs.getInt("product_id"), rs.getString("product_name"),
                                    rs.getInt("quantity"), rs.getBigDecimal("unit_price"),
                                    rs.getBigDecimal("vat_rate")));
                        }
                    }
                }
            }
        }
        return new ArrayList<>(orders.values());
    }

    /**
     * Creates a new order DAO.
     */
    public OrderDao() {
    }
}
