package com.shop.ui;

import com.shop.service.PendingUndo;
import com.shop.model.User;
import com.shop.service.AccountService;
import com.shop.service.ShopException;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import com.shop.util.Validator;
import java.sql.SQLException;

/**
 * The account settings screen: change the name, the last name or the password, or take the
 * latest change back. The screen only asks for input and prints results; the rules and the
 * SQL live in {@link AccountService}.
 */
public class AccountMenu {

    /** The business rules for the account settings. */
    private final AccountService accountService = new AccountService();

    /**
     * Shows the account settings menu and stays open until the user goes back.
     *
     * @param user the logged-in user
     */
    public void show(User user) {
        while (true) {
            ConsoleUtil.clear();
            ConsoleUtil.header("Account settings");
            System.out.println("  User name: " + user.getUsername());
            System.out.println("  Name:      " + user.getName());
            System.out.println("  Last name: " + user.getSurname());
            System.out.println();
            System.out.println("  1) Change my name");
            System.out.println("  2) Change my last name");
            System.out.println("  3) Change my password");
            System.out.println("  4) Undo my last change");
            System.out.println("  0) Back");
            int choice = InputHelper.readInt("Your choice: ", 0, 4);
            switch (choice) {
                case 1 -> changeName(user);
                case 2 -> changeSurname(user);
                case 3 -> changePassword(user);
                case 4 -> undoLastChange(user);
                default -> {
                    return;
                }
            }
        }
    }

    /**
     * Asks for a new first name and saves it after a confirmation.
     *
     * @param user the logged-in user
     */
    private void changeName(User user) {
        String name = InputHelper.readLine("New name (Enter to cancel): ");
        if (name.isEmpty()) {
            return;
        }
        if (!Validator.isValidName(name.trim())) {
            ConsoleUtil.error("The name may only contain letters, spaces, apostrophes and hyphens.");
            ConsoleUtil.pause();
            return;
        }
        if (!InputHelper.readYesNo("Change your name to '" + name.trim() + "'?")) {
            ConsoleUtil.info("Nothing was changed.");
            ConsoleUtil.pause();
            return;
        }
        try {
            accountService.changeName(user, name);
            ConsoleUtil.success("Your name was changed.");
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Asks for a new last name and saves it after a confirmation.
     *
     * @param user the logged-in user
     */
    private void changeSurname(User user) {
        String surname = InputHelper.readLine("New last name (Enter to cancel): ");
        if (surname.isEmpty()) {
            return;
        }
        if (!Validator.isValidName(surname.trim())) {
            ConsoleUtil.error("The last name may only contain letters, spaces, apostrophes and hyphens.");
            ConsoleUtil.pause();
            return;
        }
        if (!InputHelper.readYesNo("Change your last name to '" + surname.trim() + "'?")) {
            ConsoleUtil.info("Nothing was changed.");
            ConsoleUtil.pause();
            return;
        }
        try {
            accountService.changeSurname(user, surname);
            ConsoleUtil.success("Your last name was changed.");
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Asks for the current password and a new one (twice) and saves it.
     *
     * @param user the logged-in user
     */
    private void changePassword(User user) {
        String current = InputHelper.readPassword("Current password (Enter to cancel): ");
        if (current.isEmpty()) {
            return;
        }
        System.out.println(Validator.passwordRule());
        String newPassword = InputHelper.readPassword("New password: ");
        String again = InputHelper.readPassword("New password again: ");
        if (!newPassword.equals(again)) {
            ConsoleUtil.error("The two new passwords are not the same.");
            ConsoleUtil.pause();
            return;
        }
        try {
            accountService.changePassword(user, current, newPassword);
            ConsoleUtil.success("Your password was changed.");
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Shows the latest change and takes it back after a confirmation.
     *
     * @param user the logged-in user
     */
    private void undoLastChange(User user) {
        try {
            PendingUndo last = accountService.findLastChange(user);
            if (last == null) {
                ConsoleUtil.info("There is nothing to undo.");
            } else {
                System.out.println("Last change: " + last.getDescription());
                if (InputHelper.readYesNo("Undo this change?")) {
                    String password = last.isPasswordChange()
                            ? InputHelper.readPassword("Current password (Enter to cancel): ") : null;
                    if (password != null && password.isEmpty()) {
                        ConsoleUtil.info("Nothing was changed.");
                    } else {
                        accountService.undoLastChange(user, last.getLogId(), password);
                        ConsoleUtil.success("The change was undone.");
                    }
                } else {
                    ConsoleUtil.info("Nothing was changed.");
                }
            }
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Creates the account settings menu.
     */
    public AccountMenu() {
    }
}
