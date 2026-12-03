package com.shop.model;

import java.math.BigDecimal;

/**
 * Summary numbers about one seller: how many products they list, how much they sold
 * and which product sold best. It only holds values; the database access builds it.
 */
public class SellerStats {

    /** Number of products the seller lists. */
    private final int productCount;

    /** Number of listed products whose stock is 0. */
    private final int outOfStockCount;

    /** Number of different orders that contain at least one product of the seller. */
    private final int orderCount;

    /** Total number of units sold. */
    private final int unitsSold;

    /** Total revenue without VAT. */
    private final BigDecimal revenueWithoutVat;

    /** Total revenue with VAT. */
    private final BigDecimal revenueWithVat;

    /** Name of the best-selling product, or {@code null} if nothing was sold yet. */
    private final String bestSellerName;

    /** Units sold of the best-selling product, 0 if nothing was sold yet. */
    private final int bestSellerUnits;

    /**
     * Creates the statistics of a seller.
     *
     * @param productCount      number of listed products
     * @param outOfStockCount   number of listed products with stock 0
     * @param orderCount        number of orders that contain the seller's products
     * @param unitsSold         total units sold
     * @param revenueWithoutVat total revenue without VAT
     * @param revenueWithVat    total revenue with VAT
     * @param bestSellerName    name of the best-selling product, or {@code null}
     * @param bestSellerUnits   units sold of the best-selling product
     */
    public SellerStats(int productCount, int outOfStockCount, int orderCount, int unitsSold,
                       BigDecimal revenueWithoutVat, BigDecimal revenueWithVat,
                       String bestSellerName, int bestSellerUnits) {
        this.productCount = productCount;
        this.outOfStockCount = outOfStockCount;
        this.orderCount = orderCount;
        this.unitsSold = unitsSold;
        this.revenueWithoutVat = revenueWithoutVat;
        this.revenueWithVat = revenueWithVat;
        this.bestSellerName = bestSellerName;
        this.bestSellerUnits = bestSellerUnits;
    }

    /**
     * Returns the number of listed products.
     *
     * @return the product count
     */
    public int getProductCount() {
        return productCount;
    }

    /**
     * Returns the number of listed products whose stock is 0.
     *
     * @return the out-of-stock count
     */
    public int getOutOfStockCount() {
        return outOfStockCount;
    }

    /**
     * Returns the number of orders that contain at least one product of the seller.
     *
     * @return the order count
     */
    public int getOrderCount() {
        return orderCount;
    }

    /**
     * Returns the total number of units sold.
     *
     * @return the units sold
     */
    public int getUnitsSold() {
        return unitsSold;
    }

    /**
     * Returns the total revenue without VAT.
     *
     * @return the revenue before VAT
     */
    public BigDecimal getRevenueWithoutVat() {
        return revenueWithoutVat;
    }

    /**
     * Returns the total revenue with VAT.
     *
     * @return the revenue including VAT
     */
    public BigDecimal getRevenueWithVat() {
        return revenueWithVat;
    }

    /**
     * Returns the name of the best-selling product.
     *
     * @return the product name, or {@code null} if nothing was sold yet
     */
    public String getBestSellerName() {
        return bestSellerName;
    }

    /**
     * Returns how many units of the best-selling product were sold.
     *
     * @return the units sold, 0 if nothing was sold yet
     */
    public int getBestSellerUnits() {
        return bestSellerUnits;
    }
}
