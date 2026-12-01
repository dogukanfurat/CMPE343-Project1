package com.shop.model;

/**
 * The three product categories of the shop. The value names match the
 * {@code category} column of the {@code products} table; each value also
 * carries the name that is shown to the user.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public enum Category {
    /** Furniture and household goods. */
    HOME_FURNITURE("Home and Furniture"),
    /** Stationery and office supplies. */
    STATIONERY_OFFICE("Stationery and Office"),
    /** Electronic devices and accessories. */
    ELECTRONICS("Electronics");

    private final String displayName;

    /**
     * Stores the display name of a category.
     *
     * @param displayName the name shown to the user
     */
    Category(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the name shown to the user, e.g. "Home and Furniture".
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }
}