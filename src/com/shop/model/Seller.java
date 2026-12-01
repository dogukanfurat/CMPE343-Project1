package com.shop.model;

import java.util.ArrayList;

/**
 * A customer whose seller application was approved. A seller keeps every
 * customer operation (inherited from {@link Customer}) and can also manage
 * his/her own products.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class Seller extends Customer {

    /**
     * Creates a seller with the values read from the {@code users} table.
     *
     * @param userId       the user's id
     * @param username     the login name
     * @param passwordHash the hashed password
     * @param name         the first name
     * @param surname      the last name
     * @param sellerStatus the state of the seller application (normally APPROVED)
     * @param createdAt    the registration date and time, as text
     */
    public Seller(int userId, String username, String passwordHash, String name,
                  String surname, SellerStatus sellerStatus, String createdAt) {
        super(userId, username, passwordHash, name, surname, sellerStatus, createdAt);
    }

    /**
     * Returns {@link Role#SELLER}.
     *
     * @return the seller role
     */
    @Override
    public Role getRole() {
        return Role.SELLER;
    }

    /**
     * A seller is already a seller, so he/she cannot apply again.
     *
     * @return always {@code false}
     */
    @Override
    public boolean canApplyForSeller() {
        return false;
    }

    /**
     * Returns the customer menu followed by the seller entries.
     *
     * @return a new list with the seller menu entries
     */
    @Override
    public ArrayList<String> getMenuOptions() {
        ArrayList<String> options = super.getMenuOptions();
        options.add("Add a product");
        options.add("Update my products");
        options.add("Delete a product");
        options.add("Sales history of my products");
        options.add("My seller statistics");
        return options;
    }
}