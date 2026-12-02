package com.shop.model;

import java.math.BigDecimal;

/**
 * The price breakdown of a cart or an order:
 * subtotal + VAT + shipping fee - discount = total.
 */
public class PriceSummary implements Payable {

    /** Sum of prices without VAT. */
    private final BigDecimal subtotal;
    /** Sum of VAT amounts. */
    private final BigDecimal vatTotal;
    /** Shipping fee, 0 when shipping is free. */
    private final BigDecimal shippingFee;
    /** Coupon discount, 0 when no coupon is used. */
    private final BigDecimal discount;
    /** How much more must be bought for free shipping. */
    private final BigDecimal amountForFreeShipping;

    /**
     * Creates a price breakdown.
     *
     * @param subtotal              sum of prices without VAT
     * @param vatTotal              sum of VAT amounts
     * @param shippingFee           shipping fee (0 when shipping is free)
     * @param discount              coupon discount (0 when no coupon is used)
     * @param amountForFreeShipping how much more must be bought for free shipping (0 if reached)
     */
    public PriceSummary(BigDecimal subtotal, BigDecimal vatTotal, BigDecimal shippingFee,
                        BigDecimal discount, BigDecimal amountForFreeShipping) {
        this.subtotal = subtotal;
        this.vatTotal = vatTotal;
        this.shippingFee = shippingFee;
        this.discount = discount;
        this.amountForFreeShipping = amountForFreeShipping;
    }

    /**
     * Returns the final amount to pay.
     *
     * @return subtotal + VAT + shipping fee - discount
     */
    public BigDecimal getTotal() {
        return subtotal.add(vatTotal).add(shippingFee).subtract(discount);
    }

    /**
     * Returns the final amount to pay.
     *
     * @return the same value as {@link #getTotal()}
     */
    @Override
    public BigDecimal getPaymentAmount() {
        return getTotal();
    }

    /**
     * Returns the sum of prices without VAT.
     *
     * @return the subtotal
     */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /**
     * Returns the sum of VAT amounts.
     *
     * @return the VAT total
     */
    public BigDecimal getVatTotal() {
        return vatTotal;
    }

    /**
     * Returns the shipping fee.
     *
     * @return the shipping fee, 0 when shipping is free
     */
    public BigDecimal getShippingFee() {
        return shippingFee;
    }

    /**
     * Returns the coupon discount.
     *
     * @return the discount, 0 when no coupon is used
     */
    public BigDecimal getDiscount() {
        return discount;
    }

    /**
     * Returns how much more must be bought to get free shipping.
     *
     * @return the missing amount, 0 if shipping is already free
     */
    public BigDecimal getAmountForFreeShipping() {
        return amountForFreeShipping;
    }

    /**
     * Tells whether shipping is free.
     *
     * @return {@code true} if no shipping fee is charged
     */
    public boolean isShippingFree() {
        return shippingFee.signum() == 0;
    }
}
