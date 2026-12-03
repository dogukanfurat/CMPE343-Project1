package com.shop.ui;

import com.shop.model.User;
import com.shop.service.AuthService;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import com.shop.util.Validator;
import java.sql.SQLException;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * The first screen of the application: login, register or exit.
 */
public class AuthMenu {

    /** Wrong passwords allowed in a row before login is locked for a short time. */
    private static final int MAX_FAILED_LOGINS = 3;
    /** How long login stays locked after too many wrong attempts. */
    private static final long LOCK_MILLIS = 15_000;

    private final AuthService authService = new AuthService();
    private int failedLogins;
    private long lockedUntil;

    /**
     * Shows the login/register screen until the user logs in or chooses to exit.
     *
     * @return the logged-in user, or null if the user chose to exit
     */
    public User show() {
        while (true) {
            ConsoleUtil.clear();
            ConsoleUtil.header("Welcome");
            System.out.println("  1) Login");
            System.out.println("  2) Register");
            System.out.println("  0) Exit");
            int choice = InputHelper.readInt("Your choice: ", 0, 2);
            try {
                if (choice == 0) {
                    return null;
                } else if (choice == 1) {
                    User user = login();
                    if (user != null) {
                        return user;
                    }
                } else {
                    register();
                }
            } catch (SQLException e) {
                ConsoleUtil.error("Database error: " + e.getMessage());
                ConsoleUtil.pause();
            }
        }
    }

    /**
     * Asks for credentials; entering 0 at any step goes back. After
     * {@value #MAX_FAILED_LOGINS} wrong passwords in a row, login is locked for a short time.
     */
    private User login() throws SQLException {
        long waitMillis = lockedUntil - System.currentTimeMillis();
        if (waitMillis > 0) {
            ConsoleUtil.clear();
            ConsoleUtil.error("Too many failed attempts. Try again in "
                    + (waitMillis + 999) / 1000 + " seconds.");
            ConsoleUtil.pause();
            return null;
        }
        ConsoleUtil.clear();
        ConsoleUtil.header("Login");
        ConsoleUtil.info("Enter 0 at any step to go back.");
        while (true) {
            String username = InputHelper.readNonEmpty("User name: ");
            if (isCancel(username)) {
                return null;
            }
            String password = InputHelper.readPassword("Password: ");
            if (isCancel(password)) {
                return null;
            }
            Optional<User> user = authService.login(username, password);
            if (user.isPresent()) {
                failedLogins = 0;
                return user.get();
            }
            failedLogins++;
            if (failedLogins >= MAX_FAILED_LOGINS) {
                failedLogins = 0;
                lockedUntil = System.currentTimeMillis() + LOCK_MILLIS;
                ConsoleUtil.error("Too many failed attempts. Login is locked for "
                        + LOCK_MILLIS / 1000 + " seconds.");
                ConsoleUtil.pause();
                return null;
            }
            int left = MAX_FAILED_LOGINS - failedLogins;
            ConsoleUtil.error("Wrong user name or password. Try again (" + left
                    + (left == 1 ? " attempt left)." : " attempts left)."));
        }
    }

    /**
     * Collects and validates the registration data, then creates the account.
     * Entering 0 at any step cancels; nothing is saved until every step is done.
     */
    private void register() throws SQLException {
        ConsoleUtil.clear();
        ConsoleUtil.header("Register");
        ConsoleUtil.info("Enter 0 at any step to cancel.");
        String username;
        while (true) {
            username = readValid("User name (3-30 letters, digits or _): ", Validator::isValidUsername,
                    "Invalid user name. Use 3-30 letters (a-z), digits or underscore.", false);
            if (username == null) {
                return;
            }
            if (!authService.isUsernameTaken(username)) {
                break;
            }
            ConsoleUtil.error("This user name is already taken.");
        }
        String name = readValid("First name: ", Validator::isValidName,
                "Invalid name. Use letters only (Turkish letters are fine), at least 2 characters.", false);
        if (name == null) {
            return;
        }
        String surname = readValid("Last name: ", Validator::isValidName,
                "Invalid last name. Use letters only (Turkish letters are fine), at least 2 characters.",
                false);
        if (surname == null) {
            return;
        }
        String password;
        while (true) {
            password = readValid("Password (" + Validator.passwordRule() + "): ",
                    Validator::isValidPassword,
                    "Invalid password. Use " + Validator.passwordRule() + ".", true);
            if (password == null) {
                return;
            }
            String repeat = InputHelper.readPassword("Repeat password: ");
            if (isCancel(repeat)) {
                return;
            }
            if (password.equals(repeat)) {
                break;
            }
            ConsoleUtil.error("Passwords do not match.");
        }
        authService.register(username, password, name.trim(), surname.trim());
        ConsoleUtil.success("Account created. You can log in now.");
        ConsoleUtil.pause();
    }

    /** Reads a value until it is valid; returns null if the user entered 0 (cancel). */
    private String readValid(String prompt, Predicate<String> rule, String errorMessage,
                             boolean secret) {
        while (true) {
            String input = secret ? InputHelper.readPassword(prompt) : InputHelper.readLine(prompt);
            if (isCancel(input)) {
                return null;
            }
            if (rule.test(input)) {
                return input;
            }
            ConsoleUtil.error(errorMessage);
        }
    }

    private static boolean isCancel(String input) {
        return "0".equals(input);
    }

    /**
     * Creates the login and registration screen.
     */
    public AuthMenu() {
    }
}
