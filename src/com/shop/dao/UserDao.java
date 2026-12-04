package com.shop.dao;

import com.shop.model.Admin;
import com.shop.model.Customer;
import com.shop.model.Role;
import com.shop.model.Seller;
import com.shop.model.SellerStatus;
import com.shop.model.User;
import com.shop.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Data access object for the {@code users} table. All queries use
 * {@link PreparedStatement}, so user input can never change the SQL (no SQL injection).
 */
public class UserDao {

    private static final String SELECT_BY_USERNAME =
            "SELECT user_id, username, password_hash, name, surname, role, seller_status, created_at "
            + "FROM users WHERE username = ?";
    private static final String INSERT_CUSTOMER =
            "INSERT INTO users (username, password_hash, name, surname, role, seller_status) "
            + "VALUES (?, ?, ?, ?, 'CUSTOMER', 'NONE')";

    /**
     * Finds a user by user name.
     *
     * @param username the user name to look for
     * @return the user (as a {@link Customer}, {@link Seller} or {@link Admin}), or empty if none exists
     * @throws SQLException if the database cannot be reached
     */
    public Optional<User> findByUsername(String username) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_USERNAME)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Checks whether a user name is already taken.
     *
     * @param username the user name to check
     * @return true if a user with this name exists
     * @throws SQLException if the database cannot be reached
     */
    public boolean existsByUsername(String username) throws SQLException {
        return findByUsername(username).isPresent();
    }

    /**
     * Inserts a new user. Every new user is a customer without a seller application.
     *
     * @param username     unique user name
     * @param passwordHash hashed password (never the plain text)
     * @param name         first name
     * @param surname      last name
     * @throws SQLException if the insert fails (for example the user name already exists)
     */
    public void insertCustomer(String username, String passwordHash, String name, String surname)
            throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_CUSTOMER)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, name);
            statement.setString(4, surname);
            statement.executeUpdate();
        }
    }

    /**
     * Builds the user object that matches the role in the current row.
     *
     * @param rs a result set positioned on a row
     * @return the user in that row
     * @throws SQLException if a column cannot be read
     */
    private User mapRow(ResultSet rs) throws SQLException {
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
     * Creates a user data access object.
     */
    public UserDao() {
    }
}
