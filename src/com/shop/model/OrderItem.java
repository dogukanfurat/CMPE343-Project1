package com.shop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One line of a completed order. The price and VAT rate are copied at the
 * moment of purchase, so later price changes do not alter past orders.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class OrderItem implements Payable {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final int productId;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal vatRate;

    /**
     * Creates an order line with the values read from the {@code order_items} table.
     *
     * @param productId   the id of the purchased product
     * @param productName the product name, for display
     * @param quantity    the number of units bought; must be at least 1
     * @param unitPrice   the unit price without VAT at the time of purchase
     * @param vatRate     the VAT rate (percentage) at the time of purchase
     * @throws IllegalArgumentException if any value is invalid
     */
    public OrderItem(int productId, String productName, int quantity,
                     BigDecimal unitPrice, BigDecimal vatRate) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        if (vatRate == null || vatRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("VAT rate cannot be negative.");
        }
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.vatRate = vatRate;
    }

    /**
     * Creates an order line from a cart line, copying the current price and VAT rate.
     *
     * @param cartItem the cart line being purchased
     * @return the new order line
     */
    public static OrderItem fromCartItem(CartItem cartItem) {
        Product product = cartItem.getProduct();
        return new OrderItem(product.getProductId(), product.getName(),
                cartItem.getQuantity(), product.getPrice(), product.getVatRate());
    }

    /**
     * Returns the amount paid for this line, VAT included.
     *
     * @return (unit price + unit VAT) x quantity
     */
    @Override
    public BigDecimal getPaymentAmount() {
        BigDecimal unitVat = unitPrice.multiply(vatRate).divide(ONE_HUNDRED)
                .setScale(2, RoundingMode.HALF_UP);
        return unitPrice.add(unitVat).multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Returns the id of the purchased product.
     *
     * @return the product id
     */
    public int getProductId() {
        return productId;
    }

    /**
     * Returns the product name.
     *
     * @return the product name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Returns the number of units bought.
     *
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Returns the unit price without VAT at the time of purchase.
     *
     * @return the unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Returns the VAT rate at the time of purchase.
     *
     * @return the VAT rate as a percentage
     */
    public BigDecimal getVatRate() {
        return vatRate;
    }

    /**
     * Returns a short description such as "2 x Wireless Mouse".
     *
     * @return a readable description of the line
     */
    @Override
    public String toString() {
        return quantity + " x " + productName;
    }
}