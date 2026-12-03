package com.shop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One line of a seller's sales history: a product of the seller that a customer
 * bought in an order. The unit price and the VAT rate are the values saved when
 * the order was placed, so later price changes do not alter old sales.
 */
public class SaleRecord {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    /** Number of the order that contains this sale. */
    private final int orderId;

    /** Date and time of the order, as text. */
    private final String createdAt;

    /** User name of the customer who bought the product. */
    private final String buyerUsername;

    /** Name of the product that was sold. */
    private final String productName;

    /** How many units were sold. */
    private final int quantity;

    /** Price of one unit without VAT when the order was placed. */
    private final BigDecimal unitPrice;

    /** VAT rate in percent when the order was placed. */
    private final BigDecimal vatRate;

    /**
     * Creates a sale record.
     *
     * @param orderId       number of the order
     * @param createdAt     date and time of the order
     * @param buyerUsername user name of the buyer
     * @param productName   name of the sold product
     * @param quantity      number of units sold
     * @param unitPrice     price of one unit without VAT
     * @param vatRate       VAT rate in percent
     */
    public SaleRecord(int orderId, String createdAt, String buyerUsername, String productName,
                      int quantity, BigDecimal unitPrice, BigDecimal vatRate) {
        this.orderId = orderId;
        this.createdAt = createdAt;
        this.buyerUsername = buyerUsername;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.vatRate = vatRate;
    }

    /**
     * Returns the money the customer paid for this line, VAT included.
     * The VAT of one unit is rounded to 2 decimal places first, like in the product price.
     *
     * @return unit price plus VAT, multiplied by the quantity
     */
    public BigDecimal getLineTotalWithVat() {
        BigDecimal vatPerUnit = unitPrice.multiply(vatRate).divide(ONE_HUNDRED)
                .setScale(2, RoundingMode.HALF_UP);
        return unitPrice.add(vatPerUnit).multiply(new BigDecimal(quantity));
    }

    /**
     * Returns the number of the order.
     *
     * @return the order id
     */
    public int getOrderId() {
        return orderId;
    }

    /**
     * Returns the date and time of the order.
     *
     * @return the order time as text
     */
    public String getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns the user name of the buyer.
     *
     * @return the buyer's user name
     */
    public String getBuyerUsername() {
        return buyerUsername;
    }

    /**
     * Returns the name of the sold product.
     *
     * @return the product name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Returns how many units were sold.
     *
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Returns the price of one unit without VAT.
     *
     * @return the unit price at the time of the order
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Returns the VAT rate in percent.
     *
     * @return the VAT rate at the time of the order
     */
    public BigDecimal getVatRate() {
        return vatRate;
    }
}
