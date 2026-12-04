package com.shop.dao;

import com.shop.model.Category;
import com.shop.model.ItemCondition;
import com.shop.model.Product;
import com.shop.model.SaleRecord;
import com.shop.model.SellerStats;
import com.shop.util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Database access for everything a seller does: applying to become a seller, managing
 * their own products, and reading their sales history and statistics.
 * Every statement is a {@link PreparedStatement}; the values are never joined into the SQL text.
 */
public class SellerDao {

    private static final String APPLY =
            "UPDATE users SET seller_status = 'PENDING' "
            + "WHERE user_id = ? AND role = 'CUSTOMER' AND seller_status IN ('NONE', 'REJECTED')";

    private static final String SELECT_ROLE =
            "SELECT role FROM users WHERE user_id = ?";

    private static final String SELECT_PRODUCTS_OF_SELLER =
            "SELECT " + ProductDao.PRODUCT_COLUMNS + " FROM products p "
            + "WHERE p.seller_id = ? ORDER BY p.product_id";

    private static final String INSERT_PRODUCT =
            "INSERT INTO products (name, category, price, item_condition, vat_rate, stock, seller_id) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_PRODUCT =
            "UPDATE products SET name = ?, category = ?, price = ?, item_condition = ?, "
            + "vat_rate = ?, stock = ? WHERE product_id = ? AND seller_id = ?";

    private static final String COUNT_ORDER_ITEMS =
            "SELECT COUNT(*) FROM order_items WHERE product_id = ?";

    private static final String DELETE_PRODUCT =
            "DELETE FROM products WHERE product_id = ? AND seller_id = ?";

    private static final String SELECT_SALES =
            "SELECT o.order_id, o.created_at, u.username, oi.product_name, oi.quantity, "
            + "oi.unit_price, oi.vat_rate "
            + "FROM order_items oi "
            + "JOIN orders o ON o.order_id = oi.order_id "
            + "JOIN products p ON p.product_id = oi.product_id "
            + "JOIN users u ON u.user_id = o.user_id "
            + "WHERE p.seller_id = ? "
            + "ORDER BY o.created_at DESC, o.order_id DESC, p.product_id";

    private static final String SELECT_PRODUCT_COUNTS =
            "SELECT COUNT(*) AS product_count, "
            + "COALESCE(SUM(CASE WHEN stock = 0 THEN 1 ELSE 0 END), 0) AS out_of_stock "
            + "FROM products WHERE seller_id = ?";

    private static final String SELECT_SALES_TOTALS =
            "SELECT COUNT(DISTINCT oi.order_id) AS order_count, "
            + "COALESCE(SUM(oi.quantity), 0) AS units_sold, "
            + "COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS revenue, "
            + "COALESCE(SUM(oi.quantity * (oi.unit_price + ROUND(oi.unit_price * oi.vat_rate / 100, 2))), 0) "
            + "AS revenue_with_vat "
            + "FROM order_items oi JOIN products p ON p.product_id = oi.product_id "
            + "WHERE p.seller_id = ?";

    private static final String SELECT_BEST_SELLER =
            "SELECT p.name, SUM(oi.quantity) AS units "
            + "FROM order_items oi JOIN products p ON p.product_id = oi.product_id "
            + "WHERE p.seller_id = ? GROUP BY p.product_id, p.name "
            + "ORDER BY units DESC, p.name LIMIT 1";

    /**
     * Marks a customer's seller application as pending. This works only for customers whose
     * status is NONE or REJECTED, so nobody can apply twice or change an approved account.
     *
     * @param userId the customer who applies
     * @return {@code true} if the application was saved, {@code false} if the user may not apply
     * @throws SQLException if the database cannot be reached
     */
    public boolean applyForSeller(int userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(APPLY)) {
            statement.setInt(1, userId);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Reads the role of a user from the database. The role of the logged-in user object can
     * be out of date, because an admin may have changed it after the login.
     *
     * @param userId the user's id
     * @return the role name such as "SELLER", or {@code null} if there is no such user
     * @throws SQLException if the database cannot be read
     */
    public String findRole(int userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ROLE)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString("role") : null;
            }
        }
    }

    /**
     * Returns all products of one seller, ordered by product id.
     *
     * @param sellerId the seller's user id
     * @return the seller's products, empty if there are none
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Product> findProductsBySeller(int sellerId) throws SQLException {
        ArrayList<Product> products = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCTS_OF_SELLER)) {
            statement.setInt(1, sellerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    products.add(ProductDao.mapRow(rs));
                }
            }
        }
        return products;
    }

    /**
     * Adds a new product that belongs to the given seller.
     *
     * @param sellerId  the seller's user id
     * @param name      the product name
     * @param category  the product category
     * @param price     the price without VAT
     * @param condition new or second-hand
     * @param vatRate   the VAT rate in percent
     * @param stock     the number of units in stock
     * @throws SQLException if the product cannot be saved
     */
    public void insertProduct(int sellerId, String name, Category category, BigDecimal price,
                              ItemCondition condition, BigDecimal vatRate, int stock)
            throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_PRODUCT)) {
            statement.setString(1, name);
            statement.setString(2, category.name());
            statement.setBigDecimal(3, price);
            statement.setString(4, condition.name());
            statement.setBigDecimal(5, vatRate);
            statement.setInt(6, stock);
            statement.setInt(7, sellerId);
            statement.executeUpdate();
        }
    }

    /**
     * Saves the changed fields of a product. The SQL checks the seller id again, so a seller
     * can never change a product of someone else.
     *
     * @param product  the product with its new values
     * @param sellerId the seller who wants to save the change
     * @return {@code true} if a row was changed, {@code false} if the product is not theirs
     * @throws SQLException if the product cannot be saved
     */
    public boolean updateProduct(Product product, int sellerId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_PRODUCT)) {
            statement.setString(1, product.getName());
            statement.setString(2, product.getCategory().name());
            statement.setBigDecimal(3, product.getPrice());
            statement.setString(4, product.getCondition().name());
            statement.setBigDecimal(5, product.getVatRate());
            statement.setInt(6, product.getStock());
            statement.setInt(7, product.getProductId());
            statement.setInt(8, sellerId);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Tells whether a product was ever bought. Such a product cannot be deleted,
     * because the old orders refer to it.
     *
     * @param productId the product to check
     * @return {@code true} if at least one order contains the product
     * @throws SQLException if the database cannot be read
     */
    public boolean hasBeenOrdered(int productId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_ORDER_ITEMS)) {
            statement.setInt(1, productId);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Deletes a product. The SQL checks the seller id, so only the owner can delete it.
     *
     * @param productId the product to delete
     * @param sellerId  the seller who wants to delete it
     * @return {@code true} if the product was deleted, {@code false} if it is not theirs
     * @throws SQLException if the product cannot be deleted
     */
    public boolean deleteProduct(int productId, int sellerId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_PRODUCT)) {
            statement.setInt(1, productId);
            statement.setInt(2, sellerId);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Returns every sale of the seller's products, newest first.
     *
     * @param sellerId the seller's user id
     * @return the sales, empty if nothing was sold yet
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<SaleRecord> findSales(int sellerId) throws SQLException {
        ArrayList<SaleRecord> sales = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_SALES)) {
            statement.setInt(1, sellerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    sales.add(new SaleRecord(
                            rs.getInt("order_id"),
                            rs.getString("created_at"),
                            rs.getString("username"),
                            rs.getString("product_name"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("unit_price"),
                            rs.getBigDecimal("vat_rate")));
                }
            }
        }
        return sales;
    }

    /**
     * Calculates the statistics of one seller: product counts, sales totals and the
     * best-selling product.
     *
     * @param sellerId the seller's user id
     * @return the statistics; all numbers are 0 if the seller has no products or sales
     * @throws SQLException if the database cannot be read
     */
    public SellerStats findStats(int sellerId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            int productCount;
            int outOfStock;
            try (PreparedStatement statement = connection.prepareStatement(SELECT_PRODUCT_COUNTS)) {
                statement.setInt(1, sellerId);
                try (ResultSet rs = statement.executeQuery()) {
                    rs.next();
                    productCount = rs.getInt("product_count");
                    outOfStock = rs.getInt("out_of_stock");
                }
            }
            int orderCount;
            int unitsSold;
            BigDecimal revenue;
            BigDecimal revenueWithVat;
            try (PreparedStatement statement = connection.prepareStatement(SELECT_SALES_TOTALS)) {
                statement.setInt(1, sellerId);
                try (ResultSet rs = statement.executeQuery()) {
                    rs.next();
                    orderCount = rs.getInt("order_count");
                    unitsSold = rs.getInt("units_sold");
                    revenue = rs.getBigDecimal("revenue");
                    revenueWithVat = rs.getBigDecimal("revenue_with_vat");
                }
            }
            String bestName = null;
            int bestUnits = 0;
            try (PreparedStatement statement = connection.prepareStatement(SELECT_BEST_SELLER)) {
                statement.setInt(1, sellerId);
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        bestName = rs.getString("name");
                        bestUnits = rs.getInt("units");
                    }
                }
            }
            return new SellerStats(productCount, outOfStock, orderCount, unitsSold,
                    revenue, revenueWithVat, bestName, bestUnits);
        }
    }

    /**
     * Creates a seller data access object.
     */
    public SellerDao() {
    }
}
