package com.shop.dao;

import com.shop.model.UndoRecord;
import com.shop.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Database access for the account settings of a user: changing the name, the last name or
 * the password, and taking the latest change back.
 * Every statement is a {@link PreparedStatement}. A change and its undo-log entry are saved
 * in one transaction, so they never get apart.
 */
public class AccountDao {

    private static final String UPDATE_NAME =
            "UPDATE users SET name = ? WHERE user_id = ? AND name = ?";

    private static final String UPDATE_SURNAME =
            "UPDATE users SET surname = ? WHERE user_id = ? AND surname = ?";

    private static final String UPDATE_PASSWORD =
            "UPDATE users SET password_hash = ? WHERE user_id = ? AND password_hash = ?";

    private static final String INSERT_LOG =
            "INSERT INTO undo_log (user_id, action_type, target_id, old_value, new_value) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_LAST_UNDOABLE =
            "SELECT log_id, action_type, target_id, old_value, new_value FROM undo_log "
            + "WHERE user_id = ? AND action_type IN ('NAME_CHANGE', 'SURNAME_CHANGE', "
            + "'PASSWORD_CHANGE') AND undone = FALSE ORDER BY log_id DESC LIMIT 1";

    private static final String MARK_UNDONE =
            "UPDATE undo_log SET undone = TRUE WHERE log_id = ? AND user_id = ? AND undone = FALSE";

    /**
     * Changes one value of a user and writes the undo-log entry, both in one transaction.
     *
     * @param userId     the user whose value changes
     * @param actionType {@link UndoRecord#NAME_CHANGE}, {@link UndoRecord#SURNAME_CHANGE}
     *                   or {@link UndoRecord#PASSWORD_CHANGE}
     * @param oldValue   the value now stored (for a password: the hash)
     * @param newValue   the value to store (for a password: the new hash)
     * @return {@code true} if the value was changed, {@code false} if the stored value was
     *         not the expected old value
     * @throws SQLException if the change cannot be saved
     */
    public boolean changeValue(int userId, String actionType, String oldValue, String newValue)
            throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!update(connection, actionType, userId, oldValue, newValue)) {
                    connection.rollback();
                    return false;
                }
                try (PreparedStatement statement = connection.prepareStatement(INSERT_LOG)) {
                    statement.setInt(1, userId);
                    statement.setString(2, actionType);
                    statement.setInt(3, userId);
                    statement.setString(4, oldValue);
                    statement.setString(5, newValue);
                    statement.executeUpdate();
                }
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Returns the latest account change of a user that was not taken back yet.
     *
     * @param userId the user
     * @return the change, or {@code null} if there is nothing to undo
     * @throws SQLException if the database cannot be read
     */
    public UndoRecord findLastUndoable(int userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_LAST_UNDOABLE)) {
            statement.setInt(1, userId);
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
     * Takes a change back: the old value is stored again and the log entry is marked as
     * undone. Both steps are one transaction.
     *
     * @param userId the user who takes the change back
     * @param record the change to undo
     * @return {@code true} if the change was undone, {@code false} if the stored value is not
     *         the one the change had set, or the entry was already undone
     * @throws SQLException if the undo cannot be saved
     */
    public boolean undo(int userId, UndoRecord record) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                boolean changed = update(connection, record.getActionType(), userId,
                        record.getNewValue(), record.getOldValue());
                int marked;
                try (PreparedStatement statement = connection.prepareStatement(MARK_UNDONE)) {
                    statement.setInt(1, record.getLogId());
                    statement.setInt(2, userId);
                    marked = statement.executeUpdate();
                }
                if (marked != 1) {
                    connection.rollback();
                    return false;
                }
                // If the value has changed in the meantime, the entry is closed anyway, so it
                // cannot block the older entries of the log.
                connection.commit();
                return changed;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Sets the value of one column of the user, if it still has the expected current value.
     *
     * @param connection the open connection of a running transaction
     * @param actionType which value to change (name, last name or password)
     * @param userId     the user
     * @param current    the value that must be stored now
     * @param replacement the value to store
     * @return {@code true} if exactly one row was changed
     * @throws SQLException if the statement fails
     */
    private boolean update(Connection connection, String actionType, int userId,
                           String current, String replacement) throws SQLException {
        String sql;
        if (UndoRecord.NAME_CHANGE.equals(actionType)) {
            sql = UPDATE_NAME;
        } else if (UndoRecord.SURNAME_CHANGE.equals(actionType)) {
            sql = UPDATE_SURNAME;
        } else if (UndoRecord.PASSWORD_CHANGE.equals(actionType)) {
            sql = UPDATE_PASSWORD;
        } else {
            throw new IllegalArgumentException("Unknown action type: " + actionType);
        }
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, replacement);
            statement.setInt(2, userId);
            statement.setString(3, current);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Creates an account data access object.
     */
    public AccountDao() {
    }
}
