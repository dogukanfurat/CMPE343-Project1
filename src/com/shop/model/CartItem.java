package com.shop.model;

import java.math.BigDecimal;

/**
 * One line of a shopping cart: a product and how many units of it the
 * customer wants.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class CartItem implements Payable {

    private final Product product;
    private int quantity;

    /**
     * Creates a cart line.
     *
     * @param product  the product in the cart
     * @param quantity the number of units; must be at least 1
     * @throws IllegalArgumentException if the product is null or the quantity is below 1
     */
    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        this.product = product;
        this.quantity = requireValidQuantity(quantity);
    }

    /**
     * Returns the price of this line without VAT (unit price x quantity).
     *
     * @return the line subtotal
     */
    public BigDecimal getSubtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Returns the VAT of this line (unit VAT x quantity).
     *
     * @return the line VAT
     */
    public BigDecimal getVatTotal() {
        return product.getVatAmount().multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Returns the amount to pay for this line: subtotal plus VAT.
     *
     * @return the line total with VAT
     */
    @Override
    public BigDecimal getPaymentAmount() {
        return getSubtotal().add(getVatTotal());
    }

    /**
     * Returns the product of this line.
     *
     * @return the product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Returns the number of units.
     *
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Changes the number of units.
     *
     * @param quantity the new quantity; must be at least 1
     * @throws IllegalArgumentException if the quantity is below 1
     */
    public void setQuantity(int quantity) {
        this.quantity = requireValidQuantity(quantity);
    }

    /**
     * Returns a short description such as "2 x Wireless Mouse".
     *
     * @return a readable description of the line
     */
    @Override
    public String toString() {
        return quantity + " x " + product.getName();
    }

    /**
     * Checks that a quantity is at least 1.
     *
     * @param quantity the quantity to check
     * @return the same quantity, if it is valid
     * @throws IllegalArgumentException if the quantity is below 1
     */
    private static int requireValidQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        return quantity;
    }
}