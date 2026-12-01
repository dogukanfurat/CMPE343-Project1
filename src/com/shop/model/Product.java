package com.shop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A product offered by a seller. Prices are stored without VAT; the VAT is
 * added on top using the product's own VAT rate.
 *
 * <p>The setters reject invalid values (empty name, negative price, negative
 * stock), so a product object can never hold invalid data.</p>
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class Product {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final int productId;
    private String name;
    private Category category;
    private BigDecimal price;
    private ItemCondition condition;
    private BigDecimal vatRate;
    private int stock;
    private final BigDecimal avgRating;
    private final int ratingCount;
    private final int sellerId;

    /**
     * Creates a product with the values read from the {@code products} table.
     *
     * @param productId   the product's id ({@code product_id}); 0 for a product not saved yet
     * @param name        the product name
     * @param category    the category of the product
     * @param price       the unit price without VAT; must not be negative
     * @param condition   new or second-hand
     * @param vatRate     the VAT rate as a percentage, e.g. 20 for 20%; must not be negative
     * @param stock       the number of units in stock; must not be negative
     * @param avgRating   the average rating (0 when the product has no ratings)
     * @param ratingCount the number of ratings
     * @param sellerId    the id of the seller who added the product
     * @throws IllegalArgumentException if any value is invalid
     */
    public Product(int productId, String name, Category category, BigDecimal price,
                   ItemCondition condition, BigDecimal vatRate, int stock,
                   BigDecimal avgRating, int ratingCount, int sellerId) {
        this.productId = productId;
        this.name = requireText(name, "Product name");
        this.category = requireCategory(category);
        this.price = requireNotNegative(price, "Price");
        this.condition = requireCondition(condition);
        this.vatRate = requireNotNegative(vatRate, "VAT rate");
        this.stock = requireNotNegative(stock, "Stock");
        this.avgRating = requireNotNegative(avgRating, "Average rating");
        this.ratingCount = requireNotNegative(ratingCount, "Rating count");
        this.sellerId = sellerId;
    }

    /**
     * Returns the VAT amount for one unit, rounded to 2 decimal places.
     * Example: price 100.00 with a VAT rate of 20 gives 20.00.
     *
     * @return the VAT of one unit
     */
    public BigDecimal getVatAmount() {
        return price.multiply(vatRate).divide(ONE_HUNDRED).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Returns the price of one unit with VAT included.
     *
     * @return the price plus the VAT amount
     */
    public BigDecimal getPriceWithVat() {
        return price.add(getVatAmount());
    }

    /**
     * Tells whether the requested number of units is in stock.
     *
     * @param quantity the number of units wanted
     * @return {@code true} if the stock is at least {@code quantity}
     */
    public boolean hasStock(int quantity) {
        return quantity <= stock;
    }

    /**
     * Tells whether the product belongs to the given seller. Sellers may
     * update and delete only their own products.
     *
     * @param userId the id of the user who wants to change the product
     * @return {@code true} if that user is the product's seller
     */
    public boolean isOwnedBy(int userId) {
        return sellerId == userId;
    }

    /**
     * Returns the product's id.
     *
     * @return the id from the {@code product_id} column
     */
    public int getProductId() {
        return productId;
    }

    /**
     * Returns the product name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Changes the product name.
     *
     * @param name the new name
     * @throws IllegalArgumentException if the name is empty
     */
    public void setName(String name) {
        this.name = requireText(name, "Product name");
    }

    /**
     * Returns the category.
     *
     * @return the category
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Changes the category.
     *
     * @param category the new category
     * @throws IllegalArgumentException if the category is null
     */
    public void setCategory(Category category) {
        this.category = requireCategory(category);
    }

    /**
     * Returns the unit price without VAT.
     *
     * @return the price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Changes the unit price without VAT.
     *
     * @param price the new price
     * @throws IllegalArgumentException if the price is null or negative
     */
    public void setPrice(BigDecimal price) {
        this.price = requireNotNegative(price, "Price");
    }

    /**
     * Returns the condition (new or second-hand).
     *
     * @return the condition
     */
    public ItemCondition getCondition() {
        return condition;
    }

    /**
     * Changes the condition.
     *
     * @param condition the new condition
     * @throws IllegalArgumentException if the condition is null
     */
    public void setCondition(ItemCondition condition) {
        this.condition = requireCondition(condition);
    }

    /**
     * Returns the VAT rate as a percentage.
     *
     * @return the VAT rate, e.g. 20 for 20%
     */
    public BigDecimal getVatRate() {
        return vatRate;
    }

    /**
     * Changes the VAT rate.
     *
     * @param vatRate the new VAT rate as a percentage
     * @throws IllegalArgumentException if the rate is null or negative
     */
    public void setVatRate(BigDecimal vatRate) {
        this.vatRate = requireNotNegative(vatRate, "VAT rate");
    }

    /**
     * Returns the number of units in stock.
     *
     * @return the stock quantity
     */
    public int getStock() {
        return stock;
    }

    /**
     * Changes the number of units in stock.
     *
     * @param stock the new stock quantity
     * @throws IllegalArgumentException if the stock is negative
     */
    public void setStock(int stock) {
        this.stock = requireNotNegative(stock, "Stock");
    }

    /**
     * Returns the average rating.
     *
     * @return the average rating (0 if there are no ratings)
     */
    public BigDecimal getAvgRating() {
        return avgRating;
    }

    /**
     * Returns the number of ratings.
     *
     * @return the rating count
     */
    public int getRatingCount() {
        return ratingCount;
    }

    /**
     * Returns the id of the seller who added the product.
     *
     * @return the seller's user id
     */
    public int getSellerId() {
        return sellerId;
    }

    /**
     * Returns a short description such as "Oak Coffee Table (Home and Furniture, 1899.90)".
     *
     * @return a readable description of the product
     */
    @Override
    public String toString() {
        return name + " (" + category.getDisplayName() + ", " + price + ")";
    }

    /**
     * Checks that a text value is present.
     *
     * @param value     the value to check
     * @param fieldName the field name used in the error message
     * @return the same value, if it is not empty
     * @throws IllegalArgumentException if the value is null or empty
     */
    private static String requireText(String value, String fieldName) {
        if (value == null || value.length() == 0) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value;
    }

    /**
     * Checks that a category is given.
     *
     * @param category the category to check
     * @return the same category, if it is not null
     * @throws IllegalArgumentException if the category is null
     */
    private static Category requireCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
        return category;
    }

    /**
     * Checks that a condition is given.
     *
     * @param condition the condition to check
     * @return the same condition, if it is not null
     * @throws IllegalArgumentException if the condition is null
     */
    private static ItemCondition requireCondition(ItemCondition condition) {
        if (condition == null) {
            throw new IllegalArgumentException("Condition cannot be null.");
        }
        return condition;
    }

    /**
     * Checks that a decimal amount is present and not negative.
     *
     * @param value     the value to check
     * @param fieldName the field name used in the error message
     * @return the same value, if it is valid
     * @throws IllegalArgumentException if the value is null or negative
     */
    private static BigDecimal requireNotNegative(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }
        return value;
    }

    /**
     * Checks that a whole number is not negative.
     *
     * @param value     the value to check
     * @param fieldName the field name used in the error message
     * @return the same value, if it is valid
     * @throws IllegalArgumentException if the value is negative
     */
    private static int requireNotNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }
        return value;
    }
}