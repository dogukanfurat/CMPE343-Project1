package com.shop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A coupon that takes a percentage off the amount, e.g. 10%.
 * The discount is never more than {@link #MAX_DISCOUNT} TL.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class PercentageCoupon extends Coupon {

    /** The largest discount in TL a percentage coupon can give. */
    public static final BigDecimal MAX_DISCOUNT = new BigDecimal("200.00");

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    /**
     * Creates a percentage coupon.
     *
     * @param couponId          the coupon's id; 0 for a coupon not saved yet
     * @param userId            the id of the customer who owns the coupon
     * @param percent           the discount percentage; must be between 1 and 100
     * @param used              whether the coupon has already been used
     * @param earnedFromOrderId the order that won this coupon, or {@code null}
     * @throws IllegalArgumentException if the percentage is not positive or above 100
     */
    public PercentageCoupon(int couponId, int userId, BigDecimal percent, boolean used,
                            Integer earnedFromOrderId) {
        super(couponId, userId, percent, used, earnedFromOrderId);
        if (percent.compareTo(ONE_HUNDRED) > 0) {
            throw new IllegalArgumentException("A percentage cannot be above 100.");
        }
    }

    /**
     * Returns amount x percent / 100, rounded to 2 decimal places,
     * but never more than {@link #MAX_DISCOUNT}.
     * Example: 10% of 250.00 is 25.00; 20% of 5000.00 is 200.00, not 1000.00.
     *
     * @param amount the amount the coupon is applied to
     * @return the discount
     */
    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        BigDecimal discount = amount.multiply(getValue()).divide(ONE_HUNDRED)
                .setScale(2, RoundingMode.HALF_UP);
        return discount.min(MAX_DISCOUNT);
    }

    /**
     * Returns a text such as "any cart, at most 200 TL off".
     *
     * @return where the coupon can be used and its limit
     */
    @Override
    public String getRequirement() {
        return super.getRequirement() + ", at most "
                + MAX_DISCOUNT.stripTrailingZeros().toPlainString() + " TL off";
    }

    /**
     * Returns a text such as "10% off".
     *
     * @return the description of the discount
     */
    @Override
    public String getDescription() {
        return getValue().stripTrailingZeros().toPlainString() + "% off";
    }

    /**
     * Returns "PERCENT".
     *
     * @return the coupon type code
     */
    @Override
    public String getTypeCode() {
        return "PERCENT";
    }
}