package com.shop.dao;

import com.shop.model.Coupon;
import com.shop.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Reads and writes the {@code coupons} table. All queries use
 * {@link PreparedStatement}, so user input can never change the SQL.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class CouponDao {

    /** Columns selected for every coupon query. */
    private static final String COUPON_COLUMNS =
            "coupon_id, user_id, type, value, used, earned_from_order_id";

    /** Saves a new, unused coupon. */
    private static final String INSERT_COUPON =
            "INSERT INTO coupons (user_id, type, value, used, earned_from_order_id) "
            + "VALUES (?, ?, ?, FALSE, ?)";

    /** Every coupon of a user: unused ones first, newest first inside each group. */
    private static final String SELECT_ALL_OF_USER =
            "SELECT " + COUPON_COLUMNS + " FROM coupons WHERE user_id = ? "
            + "ORDER BY used, coupon_id DESC";

    /** The unused coupons of a user, oldest first. */
    private static final String SELECT_UNUSED_OF_USER =
            "SELECT " + COUPON_COLUMNS + " FROM coupons WHERE user_id = ? AND used = FALSE "
            + "ORDER BY coupon_id";

    /** Number of coupons that were won with one order (0 or 1). */
    private static final String COUNT_FOR_ORDER =
            "SELECT COUNT(*) FROM coupons WHERE earned_from_order_id = ?";

    /**
     * Saves a new coupon and returns the id the database gave it.
     *
     * @param coupon the coupon to save; its id and "used" flag are ignored
     * @return the id of the new coupon
     * @throws SQLException if the row cannot be inserted
     */
    public int insert(Coupon coupon) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(INSERT_COUPON, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, coupon.getUserId());
            statement.setString(2, coupon.getTypeCode());
            statement.setBigDecimal(3, coupon.getValue());
            if (coupon.getEarnedFromOrderId() == null) {
                statement.setNull(4, java.sql.Types.INTEGER);
            } else {
                statement.setInt(4, coupon.getEarnedFromOrderId());
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return the new coupon id.");
                }
                return keys.getInt(1);
            }
        }
    }

    /**
     * Returns every coupon of a user, unused ones first.
     *
     * @param userId the user id
     * @return the user's coupons
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Coupon> findAllByUser(int userId) throws SQLException {
        return readList(SELECT_ALL_OF_USER, userId);
    }

    /**
     * Returns the coupons of a user that can still be used.
     *
     * @param userId the user id
     * @return the user's unused coupons
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Coupon> findUnusedByUser(int userId) throws SQLException {
        return readList(SELECT_UNUSED_OF_USER, userId);
    }

    /**
     * Tells whether a coupon was already won with the given order.
     * Each order gives the right to exactly one coupon.
     *
     * @param orderId the order id
     * @return {@code true} if a coupon was already won with this order
     * @throws SQLException if the database cannot be read
     */
    public boolean existsForOrder(int orderId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_FOR_ORDER)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Runs a coupon query that has the user id as its only parameter.
     *
     * @param sql    the query
     * @param userId the user id
     * @return the coupons in the result
     * @throws SQLException if the query fails
     */
    private ArrayList<Coupon> readList(String sql, int userId) throws SQLException {
        ArrayList<Coupon> coupons = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    coupons.add(mapRow(rs));
                }
            }
        }
        return coupons;
    }

    /**
     * Builds a coupon from the current row. The type column decides whether a
     * percentage or a fixed-amount coupon is created.
     *
     * @param rs a result set positioned on a row
     * @return the coupon in that row
     * @throws SQLException if a column cannot be read
     */
    private Coupon mapRow(ResultSet rs) throws SQLException {
        int orderId = rs.getInt("earned_from_order_id");
        Integer earnedFromOrderId = rs.wasNull() ? null : orderId;
        return Coupon.create(rs.getString("type"), rs.getInt("coupon_id"), rs.getInt("user_id"),
                rs.getBigDecimal("value"), rs.getBoolean("used"), earnedFromOrderId);
    }

    /**
     * Creates a new coupon DAO.
     */
    public CouponDao() {
    }
}