package com.shop.service;

import com.shop.dao.LoginAttemptDao;
import com.shop.dao.UserDao;
import com.shop.model.User;
import com.shop.util.PasswordUtil;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Registration and login rules. Passwords are only ever stored as hashes.
 */
public class AuthService {

    /** Failed logins that lock a user name. */
    public static final int MAX_FAILED_LOGINS = 3;
    /** Length of a lock in seconds. */
    public static final int LOCK_SECONDS = 15;
    /** Longest user name that is counted; longer ones cannot exist. */
    private static final int MAX_COUNTED_LENGTH = 50;

    private final UserDao userDao = new UserDao();
    /** Failed logins and locks. */
    private final LoginAttemptDao attemptDao = new LoginAttemptDao();

    /**
     * Returns how long logging in with a user name is still locked.
     *
     * @param username the user name
     * @return the remaining seconds, 0 if it is not locked
     * @throws SQLException if the database cannot be reached
     */
    public int secondsLocked(String username) throws SQLException {
        return username.length() > MAX_COUNTED_LENGTH ? 0 : attemptDao.secondsLocked(username);
    }

    /**
     * Counts a failed login.
     *
     * @param username the user name that was tried
     * @return the attempts left, 0 if the user name is locked now
     * @throws SQLException if the database cannot be reached
     */
    public int recordFailure(String username) throws SQLException {
        if (username.length() > MAX_COUNTED_LENGTH) {
            return MAX_FAILED_LOGINS - 1;
        }
        return attemptDao.addFailure(username, MAX_FAILED_LOGINS, LOCK_SECONDS);
    }

    /**
     * Checks whether a user name is already used.
     *
     * @param username the user name to check
     * @return true if it is taken
     * @throws SQLException if the database cannot be reached
     */
    public boolean isUsernameTaken(String username) throws SQLException {
        return userDao.existsByUsername(username);
    }

    /**
     * Registers a new customer. The caller must have validated the input already.
     *
     * @param username unique user name
     * @param password plain-text password (hashed here, never stored as is)
     * @param name     first name
     * @param surname  last name
     * @throws SQLException if the database cannot be reached or the user name was taken meanwhile
     */
    public void register(String username, String password, String name, String surname)
            throws SQLException {
        userDao.insertCustomer(username, PasswordUtil.hash(password), name, surname);
    }

    /**
     * Tries to log a user in.
     *
     * @param username the user name
     * @param password the plain-text password typed by the user
     * @return the user if the credentials are correct, otherwise empty
     * @throws SQLException if the database cannot be reached
     */
    public Optional<User> login(String username, String password) throws SQLException {
        Optional<User> user = userDao.findByUsername(username);
        if (user.isPresent() && PasswordUtil.verify(password, user.get().getPasswordHash())) {
            attemptDao.clear(username);
            return user;
        }
        return Optional.empty();
    }

    /**
     * Creates an authentication service.
     */
    public AuthService() {
    }
}
