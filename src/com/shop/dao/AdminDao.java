package com.shop.dao;

import com.shop.model.Admin;
import com.shop.model.Category;
import com.shop.model.CategorySales;
import com.shop.model.Customer;
import com.shop.model.Role;
import com.shop.model.Seller;
import com.shop.model.SellerStatus;
import com.shop.model.SystemStats;
import com.shop.model.UndoRecord;
import com.shop.model.User;
import com.shop.util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Database access for the admin: seller applications, the list of users, the system
 * statistics and the undo of the admin's own decisions.
 * Every statement is a {@link PreparedStatement}; the values are never joined into the SQL text.
 * A decision and its undo-log entry are saved in one transaction, so they never get apart.
 */
public class AdminDao {

    private static final String USER_COLUMNS =
            "SELECT user_id, username, password_hash, name, surname, role, seller_status, created_at "
            + "FROM users";

    private static final String SELECT_ALL_USERS = USER_COLUMNS + " ORDER BY user_id";

    private static final String SELECT_PENDING =
            USER_COLUMNS + " WHERE role = 'CUSTOMER' AND seller_status = 'PENDING' "
            + "ORDER BY created_at, user_id";

    private static final String SELECT_ROLE =
            "SELECT role FROM users WHERE user_id = ?";

    private static final String SELECT_USERNAME =
            "SELECT username FROM users WHERE user_id = ?";

    private static final String APPROVE =
            "UPDATE users SET role = 'SELLER', seller_status = 'APPROVED' "
            + "WHERE user_id = ? AND role = 'CUSTOMER' AND seller_status = 'PENDING'";

    private static final String REJECT =
            "UPDATE users SET seller_status = 'REJECTED' "
            + "WHERE user_id = ? AND role = 'CUSTOMER' AND seller_status = 'PENDING'";

    private static final String UNDO_APPROVAL =
            "UPDATE users SET role = 'CUSTOMER', seller_status = 'PENDING' "
            + "WHERE user_id = ? AND role = 'SELLER' AND seller_status = 'APPROVED' "
            + "AND NOT EXISTS (SELECT 1 FROM products p WHERE p.seller_id = users.user_id)";

    private static final String UNDO_REJECTION =
            "UPDATE users SET seller_status = 'PENDING' "
            + "WHERE user_id = ? AND role = 'CUSTOMER' AND seller_status = 'REJECTED'";

    private static final String COUNT_PRODUCTS =
            "SELECT COUNT(*) FROM products WHERE seller_id = ?";

    private static final String INSERT_LOG =
            "INSERT INTO undo_log (user_id, action_type, target_id, old_value, new_value) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_LAST_UNDOABLE =
            "SELECT log_id, action_type, target_id, old_value, new_value FROM undo_log "
            + "WHERE user_id = ? AND action_type IN ('SELLER_APPROVED', 'SELLER_REJECTED') "
            + "AND undone = FALSE "
            + "AND NOT (action_type = 'SELLER_APPROVED' AND EXISTS "
            + "(SELECT 1 FROM products p WHERE p.seller_id = undo_log.target_id)) "
            + "ORDER BY log_id DESC LIMIT 1";

    /** Number of approvals that cannot be undone, because the seller already has products. */
    private static final String COUNT_BLOCKED =
            "SELECT COUNT(*) FROM undo_log u WHERE u.user_id = ? AND u.action_type = 'SELLER_APPROVED' "
            + "AND u.undone = FALSE AND EXISTS "
            + "(SELECT 1 FROM products p WHERE p.seller_id = u.target_id)";

    private static final String MARK_UNDONE =
            "UPDATE undo_log SET undone = TRUE WHERE log_id = ? AND user_id = ? AND undone = FALSE";

    private static final String SELECT_USER_COUNTS =
            "SELECT COUNT(*) AS total, "
            + "COALESCE(SUM(CASE WHEN role = 'CUSTOMER' THEN 1 ELSE 0 END), 0) AS customers, "
            + "COALESCE(SUM(CASE WHEN role = 'SELLER' THEN 1 ELSE 0 END), 0) AS sellers, "
            + "COALESCE(SUM(CASE WHEN role = 'ADMIN' THEN 1 ELSE 0 END), 0) AS admins, "
            + "COALESCE(SUM(CASE WHEN seller_status = 'PENDING' THEN 1 ELSE 0 END), 0) AS pending "
            + "FROM users";

    private static final String SELECT_ORDER_TOTALS =
            "SELECT COUNT(*) AS order_count, COALESCE(SUM(total), 0) AS revenue FROM orders";

    private static final String SELECT_CATEGORY_SALES =
            "SELECT COALESCE(SUM(oi.quantity), 0) AS units, "
            + "COALESCE(SUM(oi.quantity * (oi.unit_price + ROUND(oi.unit_price * oi.vat_rate / 100, 2))), 0) "
            + "AS revenue "
            + "FROM order_items oi JOIN products p ON p.product_id = oi.product_id "
            + "WHERE p.category = ?";

    /**
     * Returns all users, ordered by user id.
     *
     * @return every user
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<User> findAllUsers() throws SQLException {
        return readUsers(SELECT_ALL_USERS);
    }

    /**
     * Returns the customers whose seller application waits for a decision,
     * the oldest registration first.
     *
     * @return the applicants
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<User> findPendingApplicants() throws SQLException {
        return readUsers(SELECT_PENDING);
    }

    /**
     * Reads the role of a user from the database. The role of the logged-in user object can
     * be out of date.
     *
     * @param userId the user's id
     * @return the role name such as "ADMIN", or {@code null} if there is no such user
     * @throws SQLException if the database cannot be read
     */
    public String findRole(int userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ROLE)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString("role") : null;
            }
        }
    }

    /**
     * Returns the user name that belongs to a user id.
     *
     * @param userId the id to look up
     * @return the user name, or {@code null} if there is no such user
     * @throws SQLException if the database cannot be read
     */
    public String findUsername(int userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_USERNAME)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString("username") : null;
            }
        }
    }

    /**
     * Approves or rejects a seller application and writes the undo-log entry,
     * both in one transaction. An approval makes the customer a seller.
     *
     * @param adminId     the admin who decides
     * @param applicantId the customer who applied
     * @param approve     {@code true} to approve, {@code false} to reject
     * @return {@code true} if the decision was saved, {@code false} if the application is
     *         not pending any more
     * @throws SQLException if the decision cannot be saved
     */
    public boolean decide(int adminId, int applicantId, boolean approve) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int changed;
                try (PreparedStatement statement =
                             connection.prepareStatement(approve ? APPROVE : REJECT)) {
                    statement.setInt(1, applicantId);
                    changed = statement.executeUpdate();
                }
                if (changed != 1) {
                    connection.rollback();
                    return false;
                }
                insertLog(connection, adminId,
                        approve ? UndoRecord.SELLER_APPROVED : UndoRecord.SELLER_REJECTED,
                        applicantId, "PENDING", approve ? "APPROVED" : "REJECTED");
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Returns the latest decision of an admin that was not taken back yet.
     *
     * @param adminId the admin
     * @return the decision, or {@code null} if there is nothing to undo
     * @throws SQLException if the database cannot be read
     */
    public UndoRecord findLastUndoable(int adminId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_LAST_UNDOABLE)) {
            statement.setInt(1, adminId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new UndoRecord(rs.getInt("log_id"), rs.getString("action_type"),
                        rs.getInt("target_id"), rs.getString("old_value"),
                        rs.getString("new_value"));
            }
        }
    }

    /**
     * Tells whether the admin has approvals that cannot be undone any more.
     *
     * @param adminId the admin's user id
     * @return {@code true} if at least one approved seller already has products
     * @throws SQLException if the database cannot be read
     */
    public boolean hasBlockedApprovals(int adminId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_BLOCKED)) {
            statement.setInt(1, adminId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Tells whether a user has added any product.
     *
     * @param sellerId the user id
     * @return {@code true} if there is at least one product of this user
     * @throws SQLException if the database cannot be read
     */
    public boolean sellerHasProducts(int sellerId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_PRODUCTS)) {
            statement.setInt(1, sellerId);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Takes a decision back: the user returns to the state "application pending" and the
     * log entry is marked as undone. Both steps are one transaction.
     *
     * @param adminId the admin who takes the decision back
     * @param record  the decision to undo
     * @return {@code true} if the decision was undone, {@code false} if the user's state has
     *         changed in the meantime (the entry is then closed) or it was already undone
     * @throws SQLException if the undo cannot be saved
     */
    public boolean undoDecision(int adminId, UndoRecord record) throws SQLException {
        boolean wasApproval = UndoRecord.SELLER_APPROVED.equals(record.getActionType());
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int changed;
                try (PreparedStatement statement = connection.prepareStatement(
                        wasApproval ? UNDO_APPROVAL : UNDO_REJECTION)) {
                    statement.setInt(1, record.getTargetId());
                    changed = statement.executeUpdate();
                }
                int marked;
                try (PreparedStatement statement = connection.prepareStatement(MARK_UNDONE)) {
                    statement.setInt(1, record.getLogId());
                    statement.setInt(2, adminId);
                    marked = statement.executeUpdate();
                }
                if (marked != 1) {
                    connection.rollback();
                    return false;
                }
                // If the user's state has changed, the entry is closed anyway, so it cannot
                // block the older entries of the log.
                connection.commit();
                return changed == 1;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Calculates the system statistics: user counts, orders, revenue and the sales of
     * every category.
     *
     * @return the statistics
     * @throws SQLException if the database cannot be read
     */
    public SystemStats findSystemStats() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            int total;
            int customers;
            int sellers;
            int admins;
            int pending;
            try (PreparedStatement statement = connection.prepareStatement(SELECT_USER_COUNTS);
                 ResultSet rs = statement.executeQuery()) {
                rs.next();
                total = rs.getInt("total");
                customers = rs.getInt("customers");
                sellers = rs.getInt("sellers");
                admins = rs.getInt("admins");
                pending = rs.getInt("pending");
            }
            int orderCount;
            BigDecimal revenue;
            try (PreparedStatement statement = connection.prepareStatement(SELECT_ORDER_TOTALS);
                 ResultSet rs = statement.executeQuery()) {
                rs.next();
                orderCount = rs.getInt("order_count");
                revenue = rs.getBigDecimal("revenue");
            }
            ArrayList<CategorySales> sales = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(SELECT_CATEGORY_SALES)) {
                for (Category category : Category.values()) {
                    statement.setString(1, category.name());
                    try (ResultSet rs = statement.executeQuery()) {
                        rs.next();
                        sales.add(new CategorySales(category, rs.getInt("units"),
                                rs.getBigDecimal("revenue")));
                    }
                }
            }
            return new SystemStats(total, customers, sellers, admins, pending, orderCount,
                    revenue, sales);
        }
    }

    /**
     * Writes one entry into the undo log, using the connection of a running transaction.
     *
     * @param connection the open connection
     * @param userId     the user who made the change
     * @param actionType the kind of change
     * @param targetId   the user the change was applied to
     * @param oldValue   the value before the change
     * @param newValue   the value after the change
     * @throws SQLException if the entry cannot be written
     */
    private void insertLog(Connection connection, int userId, String actionType, int targetId,
                           String oldValue, String newValue) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_LOG)) {
            statement.setInt(1, userId);
            statement.setString(2, actionType);
            statement.setInt(3, targetId);
            statement.setString(4, oldValue);
            statement.setString(5, newValue);
            statement.executeUpdate();
        }
    }

    /**
     * Runs a query that selects users and turns every row into a user object.
     *
     * @param sql the query; it has no parameters
     * @return the users
     * @throws SQLException if the database cannot be read
     */
    private ArrayList<User> readUsers(String sql) throws SQLException {
        ArrayList<User> users = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                users.add(mapUser(rs));
            }
        }
        return users;
    }

    /**
     * Turns the current row into a customer, seller or admin object, depending on the role.
     *
     * @param rs the result set, positioned on a row of the users table
     * @return the user
     * @throws SQLException if the row cannot be read
     */
    private User mapUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String username = rs.getString("username");
        String hash = rs.getString("password_hash");
        String name = rs.getString("name");
        String surname = rs.getString("surname");
        SellerStatus status = SellerStatus.valueOf(rs.getString("seller_status"));
        String createdAt = rs.getString("created_at");
        Role role = Role.valueOf(rs.getString("role"));
        switch (role) {
            case ADMIN:
                return new Admin(id, username, hash, name, surname, status, createdAt);
            case SELLER:
                return new Seller(id, username, hash, name, surname, status, createdAt);
            default:
                return new Customer(id, username, hash, name, surname, status, createdAt);
        }
    }

    /**
     * Creates an admin data access object.
     */
    public AdminDao() {
    }
}
