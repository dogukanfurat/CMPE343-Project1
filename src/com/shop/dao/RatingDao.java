package com.shop.dao;

import com.shop.model.Product;
import com.shop.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Reads and writes the {@code ratings} table and keeps the average rating
 * of each product up to date. All queries use {@link PreparedStatement}.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class RatingDao {

    /** Products the user has bought but not rated yet. */
    private static final String SELECT_RATABLE =
            "SELECT DISTINCT " + ProductDao.PRODUCT_COLUMNS + " FROM orders o "
            + "JOIN order_items oi ON oi.order_id = o.order_id "
            + "JOIN products p ON p.product_id = oi.product_id "
            + "WHERE o.user_id = ? AND NOT EXISTS ("
            + "SELECT 1 FROM ratings r WHERE r.user_id = o.user_id AND r.product_id = p.product_id) "
            + "ORDER BY p.product_id";

    /** How many times the user has bought the product (0 means never). */
    private static final String COUNT_PURCHASES =
            "SELECT COUNT(*) FROM order_items oi JOIN orders o ON o.order_id = oi.order_id "
            + "WHERE o.user_id = ? AND oi.product_id = ?";

    /** How many ratings the user gave the product (0 or 1). */
    private static final String COUNT_RATINGS =
            "SELECT COUNT(*) FROM ratings WHERE user_id = ? AND product_id = ?";

    /** 1 if the product belongs to the user (the user is its seller), otherwise 0. */
    private static final String COUNT_OWN_PRODUCT =
            "SELECT COUNT(*) FROM products WHERE product_id = ? AND seller_id = ?";

    /** Locks the product, so ratings of the same product are saved one after another. */
    private static final String LOCK_PRODUCT =
            "SELECT product_id FROM products WHERE product_id = ? FOR UPDATE";

    /** Saves one rating. */
    private static final String INSERT_RATING =
            "INSERT INTO ratings (user_id, product_id, score) VALUES (?, ?, ?)";

    /**
     * Recalculates the rating count and the average rating of a product from
     * the ratings table. COALESCE turns the average of no ratings into 0
     * instead of NULL, so a product without ratings never gets an invalid value.
     */
    private static final String UPDATE_AVERAGE =
            "UPDATE products SET "
            + "rating_count = (SELECT COUNT(*) FROM ratings WHERE product_id = ?), "
            + "avg_rating = (SELECT COALESCE(ROUND(AVG(score), 2), 0) FROM ratings WHERE product_id = ?) "
            + "WHERE product_id = ?";

    /**
     * Returns the products the user has bought but not rated yet.
     *
     * @param userId the user id
     * @return the products that can be rated, ordered by id
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Product> findRatableProducts(int userId) throws SQLException {
        ArrayList<Product> products = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_RATABLE)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    products.add(ProductDao.mapRow(rs));
                }
            }
        }
        return products;
    }

    /**
     * Tells whether the user has bought the product at least once.
     *
     * @param userId    the user id
     * @param productId the product id
     * @return {@code true} if the product is in one of the user's orders
     * @throws SQLException if the database cannot be read
     */
    public boolean hasPurchased(int userId, int productId) throws SQLException {
        return count(COUNT_PURCHASES, userId, productId) > 0;
    }

    /**
     * Tells whether the user has already rated the product.
     *
     * @param userId    the user id
     * @param productId the product id
     * @return {@code true} if a rating exists
     * @throws SQLException if the database cannot be read
     */
    public boolean hasRated(int userId, int productId) throws SQLException {
        return count(COUNT_RATINGS, userId, productId) > 0;
    }

    /**
     * Tells whether the product belongs to the user, i.e. the user is its seller.
     *
     * @param userId    the user id
     * @param productId the product id
     * @return {@code true} if the user sells this product
     * @throws SQLException if the database cannot be read
     */
    public boolean isOwnProduct(int userId, int productId) throws SQLException {
        return count(COUNT_OWN_PRODUCT, productId, userId) > 0;
    }

    /**
     * Saves a rating and updates the product's rating count and average in one
     * transaction: either both changes are saved or neither is.
     *
     * @param userId    the user who rates
     * @param productId the rated product
     * @param score     the score
     * @throws SQLException if the database cannot be changed; nothing is saved then
     */
    public void addRating(int userId, int productId, int score) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement lock = connection.prepareStatement(LOCK_PRODUCT)) {
                    lock.setInt(1, productId);
                    lock.executeQuery().close();
                }
                try (PreparedStatement insert = connection.prepareStatement(INSERT_RATING)) {
                    insert.setInt(1, userId);
                    insert.setInt(2, productId);
                    insert.setInt(3, score);
                    insert.executeUpdate();
                }
                try (PreparedStatement update = connection.prepareStatement(UPDATE_AVERAGE)) {
                    update.setInt(1, productId);
                    update.setInt(2, productId);
                    update.setInt(3, productId);
                    update.executeUpdate();
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    /**
     * Runs a COUNT query with two whole-number parameters.
     *
     * @param sql    the query
     * @param first  the first parameter
     * @param second the second parameter
     * @return the counted number
     * @throws SQLException if the query fails
     */
    private int count(String sql, int first, int second) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, first);
            statement.setInt(2, second);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Creates a new rating DAO.
     */
    public RatingDao() {
    }
}