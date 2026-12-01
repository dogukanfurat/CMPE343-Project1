package com.shop.model;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * A completed purchase. It stores the totals that were calculated at checkout
 * and the purchased lines. Payment is cash on delivery, and a completed order
 * counts as delivered.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class Order implements Payable {

    private final int orderId;
    private final int userId;
    private final BigDecimal subtotal;
    private final BigDecimal vatTotal;
    private final BigDecimal shippingFee;
    private final BigDecimal discount;
    private final BigDecimal total;
    private final Integer couponId;
    private final String createdAt;
    private final ArrayList<OrderItem> items = new ArrayList<>();

    /**
     * Creates an order with the values read from the {@code orders} table.
     * The lines are added afterwards with {@link #addItem(OrderItem)}.
     *
     * @param orderId     the order's id
     * @param userId      the id of the customer who placed the order
     * @param subtotal    the sum of the lines without VAT
     * @param vatTotal    the sum of the VAT of the lines
     * @param shippingFee the shipping fee (0 when shipping was free)
     * @param discount    the coupon discount (0 when no coupon was used)
     * @param total       the amount paid
     * @param couponId    the id of the used coupon, or {@code null} if none was used
     * @param createdAt   the order date and time, as text
     * @throws IllegalArgumentException if an amount is null or negative
     */
    public Order(int orderId, int userId, BigDecimal subtotal, BigDecimal vatTotal,
                 BigDecimal shippingFee, BigDecimal discount, BigDecimal total,
                 Integer couponId, String createdAt) {
        this.orderId = orderId;
        this.userId = userId;
        this.subtotal = requireAmount(subtotal, "Subtotal");
        this.vatTotal = requireAmount(vatTotal, "VAT total");
        this.shippingFee = requireAmount(shippingFee, "Shipping fee");
        this.discount = requireAmount(discount, "Discount");
        this.total = requireAmount(total, "Total");
        this.couponId = couponId;
        this.createdAt = createdAt;
    }

    /**
     * Adds a purchased line to the order.
     *
     * @param item the order line
     * @throws IllegalArgumentException if the item is null
     */
    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Order item cannot be null.");
        }
        items.add(item);
    }

    /**
     * Returns a copy of the order lines, so the order itself cannot be changed from outside.
     *
     * @return a new list with the order lines
     */
    public ArrayList<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Tells whether this order contains the given product. A customer may
     * rate a product only if one of his/her orders contains it.
     *
     * @param productId the product to look for
     * @return {@code true} if the product was bought in this order
     */
    public boolean containsProduct(int productId) {
        for (OrderItem item : items) {
            if (item.getProductId() == productId) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the amount paid for the whole order.
     *
     * @return the order total
     */
    @Override
    public BigDecimal getPaymentAmount() {
        return total;
    }

    /**
     * Returns the order's id.
     *
     * @return the order id
     */
    public int getOrderId() {
        return orderId;
    }

    /**
     * Returns the id of the customer who placed the order.
     *
     * @return the customer's user id
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Returns the sum of the lines without VAT.
     *
     * @return the subtotal
     */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /**
     * Returns the total VAT.
     *
     * @return the VAT total
     */
    public BigDecimal getVatTotal() {
        return vatTotal;
    }

    /**
     * Returns the shipping fee.
     *
     * @return the shipping fee (0 if shipping was free)
     */
    public BigDecimal getShippingFee() {
        return shippingFee;
    }

    /**
     * Returns the coupon discount.
     *
     * @return the discount (0 if no coupon was used)
     */
    public BigDecimal getDiscount() {
        return discount;
    }

    /**
     * Returns the amount paid.
     *
     * @return the total
     */
    public BigDecimal getTotal() {
        return total;
    }

    /**
     * Returns the id of the coupon used in this order.
     *
     * @return the coupon id, or {@code null} if no coupon was used
     */
    public Integer getCouponId() {
        return couponId;
    }

    /**
     * Returns the order date and time.
     *
     * @return the value of the {@code created_at} column, as text
     */
    public String getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns a short description such as "Order #3 (2026-12-01 21:00:00, 1250.00)".
     *
     * @return a readable description of the order
     */
    @Override
    public String toString() {
        return "Order #" + orderId + " (" + createdAt + ", " + total + ")";
    }

    /**
     * Checks that an amount is present and not negative.
     *
     * @param amount    the amount to check
     * @param fieldName the field name used in the error message
     * @return the same amount, if it is valid
     * @throws IllegalArgumentException if the amount is null or negative
     */
    private static BigDecimal requireAmount(BigDecimal amount, String fieldName) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }
        return amount;
    }
}