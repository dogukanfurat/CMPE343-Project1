package com.shop.model;

import java.math.BigDecimal;

/**
 * A discount coupon that a customer wins after a purchase. A coupon can be
 * used once. There are two kinds, {@link PercentageCoupon} and
 * {@link FixedAmountCoupon}; each calculates its discount in its own way.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public abstract class Coupon {

    private final int couponId;
    private final int userId;
    private final BigDecimal value;
    private boolean used;
    private final Integer earnedFromOrderId;

    /**
     * Creates a coupon with the values read from the {@code coupons} table.
     *
     * @param couponId          the coupon's id; 0 for a coupon not saved yet
     * @param userId            the id of the customer who owns the coupon
     * @param value             the percentage or the amount of the discount; must be positive
     * @param used              whether the coupon has already been used
     * @param earnedFromOrderId the order that won this coupon, or {@code null}
     * @throws IllegalArgumentException if the value is null, zero or negative
     */
    public Coupon(int couponId, int userId, BigDecimal value, boolean used,
                  Integer earnedFromOrderId) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Coupon value must be positive.");
        }
        this.couponId = couponId;
        this.userId = userId;
        this.value = value;
        this.used = used;
        this.earnedFromOrderId = earnedFromOrderId;
    }

    /**
     * Creates the right kind of coupon for a type code read from the database.
     * "PERCENT" gives a {@link PercentageCoupon}, "FIXED" gives a {@link FixedAmountCoupon}.
     *
     * @param typeCode          "PERCENT" or "FIXED"
     * @param couponId          the coupon's id; 0 for a coupon not saved yet
     * @param userId            the id of the customer who owns the coupon
     * @param value             the percentage or the amount of the discount
     * @param used              whether the coupon has already been used
     * @param earnedFromOrderId the order that won this coupon, or {@code null}
     * @return the new coupon object
     * @throws IllegalArgumentException if the type code is unknown or the value is invalid
     */
    public static Coupon create(String typeCode, int couponId, int userId, BigDecimal value,
                                boolean used, Integer earnedFromOrderId) {
        if ("PERCENT".equals(typeCode)) {
            return new PercentageCoupon(couponId, userId, value, used, earnedFromOrderId);
        }
        if ("FIXED".equals(typeCode)) {
            return new FixedAmountCoupon(couponId, userId, value, used, earnedFromOrderId);
        }
        throw new IllegalArgumentException("Unknown coupon type: " + typeCode);
    }

    /**
     * Calculates the discount this coupon gives on an amount. The discount is
     * never larger than the amount itself.
     *
     * @param amount the amount the coupon is applied to
     * @return the discount
     */
    public abstract BigDecimal calculateDiscount(BigDecimal amount);

    /**
     * Returns a short text for the user, e.g. "10% off" or "50 TL off".
     *
     * @return the description of the discount
     */
    public abstract String getDescription();

    /**
     * Returns the smallest goods total (prices with VAT, without shipping) a cart needs
     * before this coupon can be used. By default there is no minimum.
     *
     * @return the minimum in TL, zero if there is none
     */
    public BigDecimal getMinimumGoods() {
        return BigDecimal.ZERO;
    }

    /**
     * Tells whether the coupon can be used on a cart.
     *
     * @param goods the goods total of the cart, with VAT
     * @return {@code true} if the cart reaches the minimum of this coupon
     */
    public boolean isUsableFor(BigDecimal goods) {
        return goods.compareTo(getMinimumGoods()) >= 0;
    }

    /**
     * Returns the usage rule of the coupon for the user.
     *
     * @return for example "carts from 500 TL", or "any cart" if there is no minimum
     */
    public String getRequirement() {
        if (getMinimumGoods().signum() == 0) {
            return "any cart";
        }
        return "carts from " + getMinimumGoods().stripTrailingZeros().toPlainString() + " TL";
    }

    /**
     * Returns the value stored in the {@code type} column: "PERCENT" or "FIXED".
     *
     * @return the coupon type code
     */
    public abstract String getTypeCode();

    /**
     * Marks the coupon as used, so it cannot be used again.
     *
     * @throws IllegalStateException if the coupon was already used
     */
    public void markUsed() {
        if (used) {
            throw new IllegalStateException("This coupon has already been used.");
        }
        used = true;
    }

    /**
     * Returns the coupon's id.
     *
     * @return the coupon id
     */
    public int getCouponId() {
        return couponId;
    }

    /**
     * Returns the id of the customer who owns the coupon.
     *
     * @return the owner's user id
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Returns the percentage or the amount of the discount.
     *
     * @return the coupon value
     */
    public BigDecimal getValue() {
        return value;
    }

    /**
     * Tells whether the coupon has already been used.
     *
     * @return {@code true} if it was used
     */
    public boolean isUsed() {
        return used;
    }

    /**
     * Returns the order that won this coupon.
     *
     * @return the order id, or {@code null} if unknown
     */
    public Integer getEarnedFromOrderId() {
        return earnedFromOrderId;
    }

    /**
     * Returns a short description such as "Coupon #4: 10% off".
     *
     * @return a readable description of the coupon
     */
    @Override
    public String toString() {
        return "Coupon #" + couponId + ": " + getDescription() + (used ? " (used)" : "");
    }
}