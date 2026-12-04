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
     * Asks for the user name and password until they match, the user cancels
     * or the login gets locked.
     *
     * @return the logged-in user, or {@code null} if nobody logged in
     * @throws SQLException if the database cannot be read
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
     * Asks for the details of a new customer account and saves it.
     *
     * @throws SQLException if the database cannot be used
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

    /**
     * Asks until the input satisfies a rule or the user types 0.
     *
     * @param prompt       text shown before the cursor
     * @param rule         returns true for acceptable input
     * @param errorMessage shown when the rule fails
     * @param secret       {@code true} to hide the typed characters
     * @return the accepted input, or {@code null} if the user cancelled
     */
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

    /**
     * Tells whether the user asked to go back.
     *
     * @param input the typed text
     * @return {@code true} if the text is 0
     */
    private static boolean isCancel(String input) {
        return "0".equals(input);
    }

    /**
     * Creates the login and registration screen.
     */
    public AuthMenu() {
    }
}
