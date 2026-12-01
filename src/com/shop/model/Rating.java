package com.shop.model;

/**
 * A customer's rating of a product he/she bought. The scale is a whole number
 * from {@link #MIN_SCORE} to {@link #MAX_SCORE}; each customer rates a product
 * at most once.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class Rating {

    /** The lowest allowed score. */
    public static final int MIN_SCORE = 1;

    /** The highest allowed score. */
    public static final int MAX_SCORE = 5;

    private final int userId;
    private final int productId;
    private final int score;
    private final String createdAt;

    /**
     * Creates a rating with the values read from the {@code ratings} table.
     *
     * @param userId    the id of the customer who rated
     * @param productId the id of the rated product
     * @param score     the score, from {@link #MIN_SCORE} to {@link #MAX_SCORE}
     * @param createdAt the rating date and time, as text
     * @throws IllegalArgumentException if the score is outside the scale
     */
    public Rating(int userId, int productId, int score, String createdAt) {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                    "Score must be between " + MIN_SCORE + " and " + MAX_SCORE + ".");
        }
        this.userId = userId;
        this.productId = productId;
        this.score = score;
        this.createdAt = createdAt;
    }

    /**
     * Returns the id of the customer who rated.
     *
     * @return the user id
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Returns the id of the rated product.
     *
     * @return the product id
     */
    public int getProductId() {
        return productId;
    }

    /**
     * Returns the score.
     *
     * @return the score
     */
    public int getScore() {
        return score;
    }

    /**
     * Returns the rating date and time.
     *
     * @return the value of the {@code created_at} column, as text
     */
    public String getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns a short description such as "4/5".
     *
     * @return a readable description of the rating
     */
    @Override
    public String toString() {
        return score + "/" + MAX_SCORE;
    }
}