package com.shop.model;

import java.math.BigDecimal;

/**
 * A coupon that takes a fixed amount off, e.g. 50 TL.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class FixedAmountCoupon extends Coupon {

    /** A cart must cost this many times the coupon amount, so the discount is at most 20%. */
    private static final BigDecimal MINIMUM_FACTOR = BigDecimal.valueOf(5);

    /**
     * Creates a fixed-amount coupon.
     *
     * @param couponId          the coupon's id; 0 for a coupon not saved yet
     * @param userId            the id of the customer who owns the coupon
     * @param amount            the discount amount in TL; must be positive
     * @param used              whether the coupon has already been used
     * @param earnedFromOrderId the order that won this coupon, or {@code null}
     */
    public FixedAmountCoupon(int couponId, int userId, BigDecimal amount, boolean used,
                             Integer earnedFromOrderId) {
        super(couponId, userId, amount, used, earnedFromOrderId);
    }

    /**
     * Returns the coupon amount, but never more than the amount it is applied
     * to. Example: a 50 TL coupon on a 30 TL amount gives 30 TL.
     *
     * @param amount the amount the coupon is applied to
     * @return the discount
     */
    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        if (getValue().compareTo(amount) > 0) {
            return amount;
        }
        return getValue();
    }

    /**
     * Returns a text such as "50 TL off".
     *
     * @return the description of the discount
     */
    @Override
    public String getDescription() {
        return getValue().stripTrailingZeros().toPlainString() + " TL off";
    }

    /**
     * Returns five times the coupon amount: a 100 TL coupon needs goods of at least 500 TL.
     *
     * @return the minimum goods total in TL
     */
    @Override
    public BigDecimal getMinimumGoods() {
        return getValue().multiply(MINIMUM_FACTOR);
    }

    /**
     * Returns "FIXED".
     *
     * @return the coupon type code
     */
    @Override
    public String getTypeCode() {
        return "FIXED";
    }
}