package com.shop.ui;

import com.shop.model.Role;
import com.shop.model.SellerStatus;
import com.shop.model.User;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.util.ArrayList;

/**
 * The menu shown after login. The options come from the user object, so every role
 * automatically sees its own menu (polymorphism).
 */
public class MainMenu {

    /**
     * Shows the menu until the user logs out.
     *
     * @param user the logged-in user
     */
    public void show(User user) {
        while (true) {
            ConsoleUtil.clear();
            ConsoleUtil.header(user.getFullName() + "  [" + user.getRole() + "]");
            showSellerApplicationStatus(user);
            ArrayList<String> options = user.getMenuOptions();
            for (int i = 0; i < options.size(); i++) {
                System.out.println("  " + (i + 1) + ") " + options.get(i));
            }
            System.out.println("  0) Logout");
            int choice = InputHelper.readInt("Your choice: ", 0, options.size());
            if (choice == 0) {
                return;
            }
            handle(user, options.get(choice - 1));
        }
    }

    /**
     * Opens the screen that belongs to a menu option.
     * The labels must match the ones in {@code Customer.getMenuOptions()} and its subclasses.
     *
     * @param user   the logged-in user
     * @param option the label of the chosen option
     */
    private void handle(User user, String option) {
        switch (option) {
            case "Browse, search and sort products" -> new ProductMenu().show(user);
            case "My shopping cart" -> new CartMenu().show(user);
            case "Checkout" -> new CheckoutMenu().show(user);
            case "My purchase history" -> new PurchaseHistoryMenu().show(user);
            case "My coupons" -> new CouponMenu().show(user);
            case "Rate a purchased product" -> new RatingMenu().show(user);
            case "Apply to become a seller" -> new SellerMenu().applyForSeller(user);
            case "Add a product" -> new SellerMenu().addProduct(user);
            case "Update my products" -> new SellerMenu().updateProducts(user);
            case "Delete a product" -> new SellerMenu().deleteProduct(user);
            case "Sales history of my products" -> new SellerMenu().showSalesHistory(user);
            case "My seller statistics" -> new SellerMenu().showStatistics(user);
            case "Evaluate seller applications" -> new AdminMenu().evaluateApplications(user);
            case "View all users" -> new AdminMenu().viewUsers(user);
            case "View all products" -> new AdminMenu().viewProducts(user);
            case "System statistics" -> new AdminMenu().showStatistics(user);
            case "Undo my last admin action" -> new AdminMenu().undoLastAction(user);
            case "Account settings" -> new AccountMenu().show(user);
            default -> {
                ConsoleUtil.warning("\"" + option + "\" is not implemented yet.");
                ConsoleUtil.pause();
            }
        }
    }

    /**
     * Tells a customer that a seller application is waiting or was rejected.
     *
     * @param user the logged-in user
     */
    private void showSellerApplicationStatus(User user) {
        if (user.getRole() != Role.CUSTOMER) {
            return;
        }
        if (user.getSellerStatus() == SellerStatus.PENDING) {
            ConsoleUtil.info("Your seller application is waiting for admin approval.");
        } else if (user.getSellerStatus() == SellerStatus.REJECTED) {
            ConsoleUtil.warning("Your seller application was rejected. You can apply again.");
        }
    }

    /**
     * Creates the main menu.
     */
    public MainMenu() {
    }
}
