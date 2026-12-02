package com.shop.service;

/**
 * Thrown when a shop rule is broken, for example when there is not enough stock.
 * The message is meant to be shown to the user as it is.
 */
public class ShopException extends Exception {

    /** Version id for serialization. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong, in plain words
     */
    public ShopException(String message) {
        super(message);
    }
}
