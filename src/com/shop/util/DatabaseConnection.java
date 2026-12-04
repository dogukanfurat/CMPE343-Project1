package com.shop.util;

import java.sql.PreparedStatement;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Provides JDBC connections to the application's MySQL database.
 *
 * <p>By default the connection uses the course settings
 * ({@code myuser@localhost}, database {@code cmpe343_proj1}). To override them,
 * create a {@code config.local.properties} file in the project root (it is ignored by git)
 * with any of the keys {@code db.url}, {@code db.user} and {@code db.password}.</p>
 */
public final class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/cmpe343_proj1"
            + "?useUnicode=true&characterEncoding=UTF-8&connectionCollation=utf8mb4_turkish_ci";
    private static final String DEFAULT_USER = "myuser";
    private static final String DEFAULT_PASSWORD = "1234";
    private static final Path CONFIG_FILE = Path.of("config.local.properties");

    private static final Properties SETTINGS = loadSettings();

    /**
     * Not used: this class only has static methods.
     */
    private DatabaseConnection() {
    }

    /**
     * Opens a new connection to the database. The caller must close it
     * (preferably with try-with-resources).
     *
     * @return an open connection
     * @throws SQLException if the database cannot be reached; the message explains the likely cause
     */
    public static Connection getConnection() throws SQLException {
        String url = SETTINGS.getProperty("db.url", DEFAULT_URL);
        String user = SETTINGS.getProperty("db.user", DEFAULT_USER);
        String password = SETTINGS.getProperty("db.password", DEFAULT_PASSWORD);
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new SQLException(describe(e), e.getSQLState(), e.getErrorCode(), e);
        }
    }

    /**
     * Checks that the tables have the columns this version needs.
     *
     * @param connection an open connection
     * @throws SQLException if the schema is old or missing; the message says what to do
     */
    public static void checkSchema(Connection connection) throws SQLException {
        String[] probes = {
            "SELECT product_name FROM order_items LIMIT 0",
            "SELECT username FROM login_attempts LIMIT 0"
        };
        for (String probe : probes) {
            try (PreparedStatement statement = connection.prepareStatement(probe)) {
                statement.executeQuery().close();
            } catch (SQLException e) {
                throw new SQLException("The database tables are missing or outdated. "
                        + "Run ./scripts/setup-db.sh and start again.", e);
            }
        }
    }

    /**
     * Checks whether the database can be reached.
     *
     * @return {@code true} if a connection could be opened, {@code false} otherwise
     */
    public static boolean isAvailable() {
        try (Connection ignored = getConnection()) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Reads the optional local configuration file.
     *
     * @return the settings of the file, empty if there is none
     */
    private static Properties loadSettings() {
        Properties props = new Properties();
        if (Files.isReadable(CONFIG_FILE)) {
            try (InputStream in = Files.newInputStream(CONFIG_FILE)) {
                props.load(in);
            } catch (IOException e) {
                System.err.println("Could not read " + CONFIG_FILE + ", using default settings.");
            }
        }
        return props;
    }

    /**
     * Extracts "host:port" from a JDBC URL such as jdbc:mysql://localhost:3306/db?x=y.
     *
     * @param url the JDBC URL
     * @return the host and port, or the whole text if it is not a URL
     */
    private static String serverOf(String url) {
        int start = url.indexOf("//");
        if (start < 0) {
            return url;
        }
        String rest = url.substring(start + 2);
        int end = rest.length();
        for (char c : new char[] {'/', '?'}) {
            int i = rest.indexOf(c);
            if (i >= 0 && i < end) {
                end = i;
            }
        }
        return rest.substring(0, end);
    }

    /**
     * Turns a connection error into a message that explains the likely cause.
     *
     * @param e the error from the driver
     * @return the message for the user
     */
    private static String describe(SQLException e) {
        int code = e.getErrorCode();
        if (code == 1045) {
            return "Access denied: check the database user name and password.";
        }
        if (code == 1044 || code == 1049) {
            return "Database 'cmpe343_proj1' is missing or the user has no access to it. "
                    + "Create it and grant access (see docs/PLAN.md).";
        }
        if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            return "Cannot reach the MySQL server on " + serverOf(SETTINGS.getProperty("db.url", DEFAULT_URL))
                    + ". Is MySQL running?";
        }
        return "Database error: " + e.getMessage();
    }
}
