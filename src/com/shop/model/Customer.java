package com.shop.model;

import java.util.ArrayList;

/**
 * A user who can shop. Every newly registered user is a customer.
 * {@link Seller} and {@link Admin} extend this class, because they can do
 * everything a customer can do.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class Customer extends User {

    /**
     * Creates a customer with the values read from the {@code users} table.
     *
     * @param userId       the user's id
     * @param username     the login name
     * @param passwordHash the hashed password
     * @param name         the first name
     * @param surname      the last name
     * @param sellerStatus the state of the seller application
     * @param createdAt    the registration date and time, as text
     */
    public Customer(int userId, String username, String passwordHash, String name,
                    String surname, SellerStatus sellerStatus, String createdAt) {
        super(userId, username, passwordHash, name, surname, sellerStatus, createdAt);
    }

    /**
     * Returns {@link Role#CUSTOMER}.
     *
     * @return the customer role
     */
    @Override
    public Role getRole() {
        return Role.CUSTOMER;
    }

    /**
     * Tells whether this user may apply to become a seller: only a customer
     * who has never applied, or whose last application was rejected.
     *
     * @return {@code true} if a new application is allowed
     */
    public boolean canApplyForSeller() {
        return getSellerStatus() == SellerStatus.NONE
                || getSellerStatus() == SellerStatus.REJECTED;
    }

    /**
     * Returns the customer menu. "Apply to become a seller" is added only when
     * {@link #canApplyForSeller()} allows it; subclasses override that method,
     * so they never see this entry.
     *
     * @return a new list with the customer menu entries
     */
    @Override
    public ArrayList<String> getMenuOptions() {
        ArrayList<String> options = new ArrayList<>();
        options.add("Browse, search and sort products");
        options.add("My shopping cart");
        options.add("Checkout");
        options.add("My coupons");
        options.add("Rate a purchased product");
        options.add("My purchase history");
        options.add("Account settings");
        if (canApplyForSeller()) {
            options.add("Apply to become a seller");
        }
        return options;
    }
}