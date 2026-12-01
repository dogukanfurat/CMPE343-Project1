package com.shop.model;

/**
 * The condition of a product: new or second-hand. The value names match the
 * {@code item_condition} column of the {@code products} table.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public enum ItemCondition {
    /** A product that has never been used. */
    NEW("New"),
    /** A product that has been used before. */
    SECOND_HAND("Second-hand");

    private final String displayName;

    /**
     * Stores the display name of a condition.
     *
     * @param displayName the name shown to the user
     */
    ItemCondition(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the name shown to the user, e.g. "Second-hand".
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }
}