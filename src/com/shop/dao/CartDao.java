package com.shop.dao;

import com.shop.model.CartItem;
import com.shop.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Reads and changes the {@code cart_items} table.
 * Methods that take a {@link Connection} run inside the caller's transaction
 * and do not close the connection.
 */
public class CartDao {

    /** Cart rows of a user joined with their products. */
    private static final String SELECT_CART =
            "SELECT c.quantity, " + ProductDao.PRODUCT_COLUMNS
            + " FROM cart_items c JOIN products p ON p.product_id = c.product_id"
            + " WHERE c.user_id = ? ORDER BY p.product_id";

    /** Same as {@link #SELECT_CART}, but locks the rows until the transaction ends. */
    private static final String SELECT_CART_FOR_UPDATE = SELECT_CART + " FOR UPDATE";

    /** Quantity of one product in a user's cart. */
    private static final String SELECT_QUANTITY =
            "SELECT quantity FROM cart_items WHERE user_id = ? AND product_id = ?";

    /** Adds a product to the cart or increases its quantity if it is already there. */
    private static final String ADD_OR_INCREASE =
            "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE quantity = quantity + ?";

    /** Sets the quantity of a product in the cart. */
    private static final String UPDATE_QUANTITY =
            "UPDATE cart_items SET quantity = ? WHERE user_id = ? AND product_id = ?";

    /** Removes one product from the cart. */
    private static final String DELETE_ITEM =
            "DELETE FROM cart_items WHERE user_id = ? AND product_id = ?";

    /** Removes every product from a user's cart. */
    private static final String DELETE_ALL =
            "DELETE FROM cart_items WHERE user_id = ?";

    /**
     * Returns the cart of a user with up-to-date product data.
     *
     * @param userId the user id
     * @return the cart items, ordered by product id
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<CartItem> findByUser(int userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return readCart(connection, SELECT_CART, userId);
        }
    }

    /**
     * Returns the cart of a user and locks the cart rows and their product rows
     * until the transaction ends, so no other order can change the stock meanwhile.
     *
     * @param connection a connection with an open transaction
     * @param userId     the user id
     * @return the cart items, ordered by product id
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<CartItem> findByUserForUpdate(Connection connection, int userId)
            throws SQLException {
        return readCart(connection, SELECT_CART_FOR_UPDATE, userId);
    }

    /**
     * Returns how many units of a product are already in the user's cart.
     *
     * @param userId    the user id
     * @param productId the product id
     * @return the quantity, or 0 if the product is not in the cart
     * @throws SQLException if the database cannot be read
     */
    public int getQuantity(int userId, int productId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_QUANTITY)) {
            statement.setInt(1, userId);
            statement.setInt(2, productId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt("quantity") : 0;
            }
        }
    }

    /**
     * Adds a product to the cart, or increases its quantity if it is already there.
     *
     * @param userId    the user id
     * @param productId the product id
     * @param quantity  how many units to add (at least 1)
     * @throws SQLException if the database cannot be changed
     */
    public void addOrIncrease(int userId, int productId, int quantity) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(ADD_OR_INCREASE)) {
            statement.setInt(1, userId);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            statement.setInt(4, quantity);
            statement.executeUpdate();
        }
    }

    /**
     * Sets the quantity of a product that is already in the cart.
     *
     * @param userId    the user id
     * @param productId the product id
     * @param quantity  the new quantity (at least 1)
     * @throws SQLException if the database cannot be changed
     */
    public void updateQuantity(int userId, int productId, int quantity) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_QUANTITY)) {
            statement.setInt(1, quantity);
            statement.setInt(2, userId);
            statement.setInt(3, productId);
            statement.executeUpdate();
        }
    }

    /**
     * Removes one product from the cart.
     *
     * @param userId    the user id
     * @param productId the product id
     * @throws SQLException if the database cannot be changed
     */
    public void remove(int userId, int productId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_ITEM)) {
            statement.setInt(1, userId);
            statement.setInt(2, productId);
            statement.executeUpdate();
        }
    }

    /**
     * Empties the cart of a user inside the caller's transaction.
     *
     * @param connection a connection with an open transaction
     * @param userId     the user id
     * @throws SQLException if the database cannot be changed
     */
    public void clear(Connection connection, int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_ALL)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        }
    }

    /**
     * Runs a cart query on the given connection and maps the rows to cart items.
     *
     * @param connection the connection to use (not closed here)
     * @param sql        the cart query, with the user id as its only parameter
     * @param userId     the user id
     * @return the cart items
     * @throws SQLException if the query fails
     */
    private ArrayList<CartItem> readCart(Connection connection, String sql, int userId)
            throws SQLException {
        ArrayList<CartItem> items = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(new CartItem(ProductDao.mapRow(rs), rs.getInt("quantity")));
                }
            }
        }
        return items;
    }

    /**
     * Creates a new cart DAO.
     */
    public CartDao() {
    }
}
