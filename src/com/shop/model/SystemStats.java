package com.shop.model;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * Numbers about the whole shop, shown to the admin: how many users there are,
 * how many orders were placed, the total revenue and the sales of each category.
 * It only holds values; the database access builds it.
 */
public class SystemStats {

    /** Number of all users. */
    private final int userCount;

    /** Number of users with the role CUSTOMER. */
    private final int customerCount;

    /** Number of users with the role SELLER. */
    private final int sellerCount;

    /** Number of users with the role ADMIN. */
    private final int adminCount;

    /** Number of seller applications that wait for a decision. */
    private final int pendingApplications;

    /** Number of orders that were placed. */
    private final int orderCount;

    /** Total of all orders: what the customers have to pay, VAT and shipping included. */
    private final BigDecimal totalRevenue;

    /** Sales of every category. */
    private final ArrayList<CategorySales> categorySales;

    /**
     * Creates the system statistics.
     *
     * @param userCount           number of all users
     * @param customerCount       number of customers
     * @param sellerCount         number of sellers
     * @param adminCount          number of admins
     * @param pendingApplications number of seller applications waiting for a decision
     * @param orderCount          number of orders
     * @param totalRevenue        total of all orders
     * @param categorySales       sales of every category
     */
    public SystemStats(int userCount, int customerCount, int sellerCount, int adminCount,
                       int pendingApplications, int orderCount, BigDecimal totalRevenue,
                       ArrayList<CategorySales> categorySales) {
        this.userCount = userCount;
        this.customerCount = customerCount;
        this.sellerCount = sellerCount;
        this.adminCount = adminCount;
        this.pendingApplications = pendingApplications;
        this.orderCount = orderCount;
        this.totalRevenue = totalRevenue;
        this.categorySales = categorySales;
    }

    /**
     * Returns the number of all users.
     *
     * @return the user count
     */
    public int getUserCount() {
        return userCount;
    }

    /**
     * Returns the number of customers.
     *
     * @return the customer count
     */
    public int getCustomerCount() {
        return customerCount;
    }

    /**
     * Returns the number of sellers.
     *
     * @return the seller count
     */
    public int getSellerCount() {
        return sellerCount;
    }

    /**
     * Returns the number of admins.
     *
     * @return the admin count
     */
    public int getAdminCount() {
        return adminCount;
    }

    /**
     * Returns the number of seller applications that wait for a decision.
     *
     * @return the number of pending applications
     */
    public int getPendingApplications() {
        return pendingApplications;
    }

    /**
     * Returns the number of orders.
     *
     * @return the order count
     */
    public int getOrderCount() {
        return orderCount;
    }

    /**
     * Returns the total of all orders.
     *
     * @return the total revenue
     */
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    /**
     * Returns the sales of every category.
     *
     * @return the category sales
     */
    public ArrayList<CategorySales> getCategorySales() {
        return categorySales;
    }
}
