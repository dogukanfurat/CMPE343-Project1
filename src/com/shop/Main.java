package com.shop;

import com.shop.ui.Animation;
import com.shop.util.ConsoleUtil;
import com.shop.util.DatabaseConnection;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.NoSuchElementException;

/**
 * Entry point of the terminal e-commerce application.
 */
public final class Main {

    private Main() {
    }

    /**
     * Starts the application.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Animation.playStartup();

        try (Connection ignored = DatabaseConnection.getConnection()) {
            ConsoleUtil.success("Database connection OK.");
        } catch (SQLException e) {
            ConsoleUtil.error(e.getMessage());
            System.exit(1);
        }

        try {
            // TODO: show the login/register screen and role menus (see docs/PLAN.md, section 3).
            ConsoleUtil.info("Login and menus are not implemented yet.");
        } catch (NoSuchElementException e) {
            System.out.println();
            ConsoleUtil.info("Input closed. Goodbye!");
        }
        Animation.playShutdown();
    }
}
