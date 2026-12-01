package com.shop.model;

import java.util.ArrayList;

/**
 * Base class of every user in the system. It holds the data that all roles
 * share and cannot be instantiated on its own: every real user is a
 * {@link Customer}, {@link Seller} or {@link Admin}.
 *
 * <p>The fields are private (encapsulation); other classes read them through
 * getters and change only the editable ones through setters.</p>
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public abstract class User {

    private final int userId;
    private final String username;
    private String passwordHash;
    private String name;
    private String surname;
    private SellerStatus sellerStatus;
    private final String createdAt;

    /**
     * Creates a user with the values read from the {@code users} table.
     *
     * @param userId       the user's id ({@code user_id})
     * @param username     the login name
     * @param passwordHash the hashed password; never the plain password
     * @param name         the first name (Turkish letters are allowed)
     * @param surname      the last name (Turkish letters are allowed)
     * @param sellerStatus the state of the user's seller application
     * @param createdAt    the registration date and time, as text
     * @throws IllegalArgumentException if a required text value is empty or {@code sellerStatus} is null
     */
    public User(int userId, String username, String passwordHash, String name,
                String surname, SellerStatus sellerStatus, String createdAt) {
        this.userId = userId;
        this.username = requireText(username, "Username");
        this.passwordHash = requireText(passwordHash, "Password hash");
        this.name = requireText(name, "Name");
        this.surname = requireText(surname, "Surname");
        if (sellerStatus == null) {
            throw new IllegalArgumentException("Seller status cannot be null.");
        }
        this.sellerStatus = sellerStatus;
        this.createdAt = createdAt;
    }

    /**
     * Returns the role of this user. Each subclass answers differently
     * (polymorphism), so the role never has to be stored in a separate field.
     *
     * @return the user's role
     */
    public abstract Role getRole();

    /**
     * Returns the menu entries this user may choose from, in display order.
     * Subclasses extend the list of their superclass.
     *
     * @return a new list with the menu entries
     */
    public abstract ArrayList<String> getMenuOptions();

    /**
     * Returns the name and surname separated by a space, e.g. "Göktuğ Ateş".
     * It is shown at the top of every menu.
     *
     * @return the full name
     */
    public String getFullName() {
        return name + " " + surname;
    }

    /**
     * Returns the user's id.
     *
     * @return the id from the {@code user_id} column
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Returns the login name.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the stored password hash.
     *
     * @return the password hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Replaces the stored password hash (used when the password is changed).
     *
     * @param passwordHash the new hash, produced by {@code PasswordUtil.hash}
     * @throws IllegalArgumentException if the hash is empty
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = requireText(passwordHash, "Password hash");
    }

    /**
     * Returns the first name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Changes the first name (account settings).
     *
     * @param name the new first name
     * @throws IllegalArgumentException if the name is empty
     */
    public void setName(String name) {
        this.name = requireText(name, "Name");
    }

    /**
     * Returns the last name.
     *
     * @return the surname
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Changes the last name (account settings).
     *
     * @param surname the new last name
     * @throws IllegalArgumentException if the surname is empty
     */
    public void setSurname(String surname) {
        this.surname = requireText(surname, "Surname");
    }

    /**
     * Returns the state of the user's seller application.
     *
     * @return the seller status
     */
    public SellerStatus getSellerStatus() {
        return sellerStatus;
    }

    /**
     * Changes the state of the seller application.
     *
     * @param sellerStatus the new status
     * @throws IllegalArgumentException if the status is null
     */
    public void setSellerStatus(SellerStatus sellerStatus) {
        if (sellerStatus == null) {
            throw new IllegalArgumentException("Seller status cannot be null.");
        }
        this.sellerStatus = sellerStatus;
    }

    /**
     * Returns the registration date and time.
     *
     * @return the value of the {@code created_at} column, as text
     */
    public String getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns a short description such as "Göktuğ Ateş (cust, CUSTOMER)".
     *
     * @return a readable description of the user
     */
    @Override
    public String toString() {
        return getFullName() + " (" + username + ", " + getRole() + ")";
    }

    /**
     * Checks that a text value is present.
     *
     * @param value     the value to check
     * @param fieldName the field name used in the error message
     * @return the same value, if it is not empty
     * @throws IllegalArgumentException if the value is null or empty
     */
    private static String requireText(String value, String fieldName) {
        if (value == null || value.length() == 0) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value;
    }
}