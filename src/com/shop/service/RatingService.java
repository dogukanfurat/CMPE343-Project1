package com.shop.service;

import java.sql.SQLIntegrityConstraintViolationException;
import com.shop.dao.RatingDao;
import com.shop.model.Product;
import com.shop.model.Rating;
import com.shop.model.User;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Rating rules: a customer may rate a product only if he/she has bought it,
 * only once, and never his/her own product. The score is a whole number from
 * {@link Rating#MIN_SCORE} to {@link Rating#MAX_SCORE}; the product's average
 * is the simple average of all its scores.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class RatingService {

    /** Access to the ratings table. */
    private final RatingDao ratingDao = new RatingDao();

    /**
     * Returns the products the user has bought but not rated yet.
     *
     * @param user the logged-in user
     * @return the products that can be rated
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Product> getRatableProducts(User user) throws SQLException {
        return ratingDao.findRatableProducts(user.getUserId());
    }

    /**
     * Saves a rating after checking every rule, and updates the product's average.
     *
     * @param user      the logged-in user
     * @param productId the product to rate
     * @param score     the score
     * @throws ShopException if a rule is broken (score out of range, not bought,
     *                       already rated or own product)
     * @throws SQLException  if the database cannot be used
     */
    public void rate(User user, int productId, int score) throws ShopException, SQLException {
        if (score < Rating.MIN_SCORE || score > Rating.MAX_SCORE) {
            throw new ShopException("The score must be between " + Rating.MIN_SCORE
                    + " and " + Rating.MAX_SCORE + ".");
        }
        int userId = user.getUserId();
        if (ratingDao.isOwnProduct(userId, productId)) {
            throw new ShopException("You cannot rate your own product.");
        }
        if (!ratingDao.hasPurchased(userId, productId)) {
            throw new ShopException("You can only rate products you have bought.");
        }
        if (ratingDao.hasRated(userId, productId)) {
            throw new ShopException("You have already rated this product.");
        }
        try {
            ratingDao.addRating(userId, productId, score);
        } catch (SQLIntegrityConstraintViolationException e) {
            // Another session of the same user saved a rating just now.
            throw new ShopException("You have already rated this product.");
        }
    }

    /**
     * Creates a new rating service.
     */
    public RatingService() {
    }
}