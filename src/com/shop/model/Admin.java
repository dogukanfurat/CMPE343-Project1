package com.shop.model;

import java.util.ArrayList;

/**
 * The system administrator. An admin keeps every customer operation
 * (inherited from {@link Customer}), evaluates seller applications, views all
 * users and products without editing them, and can undo his/her own decisions.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class Admin extends Customer {

    /**
     * Creates an admin with the values read from the {@code users} table.
     *
     * @param userId       the user's id
     * @param username     the login name
     * @param passwordHash the hashed password
     * @param name         the first name
     * @param surname      the last name
     * @param sellerStatus the state of the seller application (normally NONE)
     * @param createdAt    the registration date and time, as text
     */
    public Admin(int userId, String username, String passwordHash, String name,
                 String surname, SellerStatus sellerStatus, String createdAt) {
        super(userId, username, passwordHash, name, surname, sellerStatus, createdAt);
    }

    /**
     * Returns {@link Role#ADMIN}.
     *
     * @return the admin role
     */
    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    /**
     * An admin cannot apply to become a seller.
     *
     * @return always {@code false}
     */
    @Override
    public boolean canApplyForSeller() {
        return false;
    }

    /**
     * Returns the customer menu followed by the admin entries.
     *
     * @return a new list with the admin menu entries
     */
    @Override
    public ArrayList<String> getMenuOptions() {
        ArrayList<String> options = super.getMenuOptions();
        options.add("Evaluate seller applications");
        options.add("View all users");
        options.add("View all products");
        options.add("System statistics");
        options.add("Undo my last admin action");
        return options;
    }
}