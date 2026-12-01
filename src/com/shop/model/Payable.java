package com.shop.model;

import java.math.BigDecimal;

/**
 * Anything the customer pays for: a cart line, an order line or a whole order.
 * Implementing this interface lets the application treat all of them the same
 * way when it needs an amount to pay.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public interface Payable {

    /**
     * Returns the amount the customer pays for this item, VAT included.
     *
     * @return the amount to pay
     */
    BigDecimal getPaymentAmount();
}