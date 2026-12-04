package com.shop;

import com.shop.model.User;
import com.shop.ui.Animation;
import com.shop.ui.AuthMenu;
import com.shop.ui.MainMenu;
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

    /**
     * Not used: this class only has static methods.
     */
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

        try (Connection connection = DatabaseConnection.getConnection()) {
            DatabaseConnection.checkSchema(connection);
            ConsoleUtil.success("Database connection OK.");
        } catch (SQLException e) {
            ConsoleUtil.error(e.getMessage());
            System.exit(1);
        }

        try {
            AuthMenu authMenu = new AuthMenu();
            MainMenu mainMenu = new MainMenu();
            User user;
            while ((user = authMenu.show()) != null) {
                mainMenu.show(user);
            }
        } catch (NoSuchElementException e) {
            System.out.println();
            ConsoleUtil.info("Input closed. Goodbye!");
        }
        Animation.playShutdown();
    }
}
