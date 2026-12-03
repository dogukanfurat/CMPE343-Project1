package com.shop.model;

import java.math.BigDecimal;

/**
 * How much was sold in one product category. Used in the system statistics of the admin.
 */
public class CategorySales {

    /** The product category. */
    private final Category category;

    /** Number of units sold in this category. */
    private final int unitsSold;

    /** Money paid for the items of this category, VAT included. */
    private final BigDecimal revenueWithVat;

    /**
     * Creates the sales numbers of a category.
     *
     * @param category       the product category
     * @param unitsSold      number of units sold
     * @param revenueWithVat money paid for the items, VAT included
     */
    public CategorySales(Category category, int unitsSold, BigDecimal revenueWithVat) {
        this.category = category;
        this.unitsSold = unitsSold;
        this.revenueWithVat = revenueWithVat;
    }

    /**
     * Returns the category.
     *
     * @return the product category
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returns the number of units sold in the category.
     *
     * @return the units sold
     */
    public int getUnitsSold() {
        return unitsSold;
    }

    /**
     * Returns the money paid for the items of the category, VAT included.
     *
     * @return the revenue with VAT
     */
    public BigDecimal getRevenueWithVat() {
        return revenueWithVat;
    }
}
