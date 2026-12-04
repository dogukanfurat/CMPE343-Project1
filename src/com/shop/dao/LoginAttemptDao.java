package com.shop.dao;

import com.shop.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Reads and writes the {@code login_attempts} table: failed logins and locks per user name.
 */
public class LoginAttemptDao {

    /** Seconds a user name is still locked. */
    private static final String SELECT_LOCK =
            "SELECT GREATEST(COALESCE(TIMESTAMPDIFF(SECOND, NOW(), locked_until), 0), 0) "
            + "FROM login_attempts WHERE username = ?";
    /** Counts one more failed login. */
    private static final String ADD_FAILURE =
            "INSERT INTO login_attempts (username, failures) VALUES (?, 1) "
            + "ON DUPLICATE KEY UPDATE failures = failures + 1";
    /** The failed logins counted so far. */
    private static final String SELECT_FAILURES =
            "SELECT failures FROM login_attempts WHERE username = ?";
    /** Locks a user name and starts counting again. */
    private static final String LOCK =
            "UPDATE login_attempts SET failures = 0, locked_until = TIMESTAMPADD(SECOND, ?, NOW()) "
            + "WHERE username = ?";
    /** Forgets the failed logins after a successful one. */
    private static final String CLEAR =
            "DELETE FROM login_attempts WHERE username = ?";

    /**
     * Creates a new login attempt DAO.
     */
    public LoginAttemptDao() {
    }

    /**
     * Returns how long a user name stays locked.
     *
     * @param username the user name
     * @return the remaining seconds, 0 if it is not locked
     * @throws SQLException if the database cannot be read
     */
    public int secondsLocked(String username) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_LOCK)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Counts a failed login and locks the user name when the limit is reached.
     *
     * @param username    the user name
     * @param maxFailures failures that cause a lock
     * @param lockSeconds length of the lock
     * @return the attempts left, 0 if the user name is locked now
     * @throws SQLException if the database cannot be used
     */
    public int addFailure(String username, int maxFailures, int lockSeconds) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(ADD_FAILURE)) {
                    statement.setString(1, username);
                    statement.executeUpdate();
                }
                int failures;
                try (PreparedStatement statement = connection.prepareStatement(SELECT_FAILURES)) {
                    statement.setString(1, username);
                    try (ResultSet rs = statement.executeQuery()) {
                        rs.next();
                        failures = rs.getInt(1);
                    }
                }
                if (failures >= maxFailures) {
                    try (PreparedStatement statement = connection.prepareStatement(LOCK)) {
                        statement.setInt(1, lockSeconds);
                        statement.setString(2, username);
                        statement.executeUpdate();
                    }
                }
                connection.commit();
                return Math.max(maxFailures - failures, 0);
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Forgets the failed logins of a user name.
     *
     * @param username the user name
     * @throws SQLException if the database cannot be used
     */
    public void clear(String username) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(CLEAR)) {
            statement.setString(1, username);
            statement.executeUpdate();
        }
    }
}
