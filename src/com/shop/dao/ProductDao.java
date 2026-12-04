package com.shop.dao;

import com.shop.model.Category;
import com.shop.model.ItemCondition;
import com.shop.model.Product;
import com.shop.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Reads products from the {@code products} table.
 * All queries use {@link PreparedStatement}; sorting is done in the service layer.
 */
public class ProductDao {

    /** Columns selected for every product query. */
    static final String PRODUCT_COLUMNS =
            "p.product_id, p.name, p.category, p.price, p.item_condition, p.vat_rate, "
            + "p.stock, p.avg_rating, p.rating_count, p.seller_id";

    /** Every product. */
    private static final String SELECT_ALL =
            "SELECT " + PRODUCT_COLUMNS + " FROM products p ORDER BY p.product_id";

    /** Products of one category. */
    private static final String SELECT_BY_CATEGORY =
            "SELECT " + PRODUCT_COLUMNS + " FROM products p WHERE p.category = ? "
            + "ORDER BY p.product_id";

    /**
     * Name search. Two collations are tried, so that both "MIRROR" finds "Mirror"
     * and the Turkish pairs I/ı and İ/i match each other.
     */
    private static final String SELECT_BY_NAME =
            "SELECT " + PRODUCT_COLUMNS + " FROM products p "
            + "WHERE p.name COLLATE utf8mb4_0900_ai_ci LIKE ? "
            + "OR p.name COLLATE utf8mb4_turkish_ci LIKE ? "
            + "ORDER BY p.product_id";

    /** One product by id. */
    private static final String SELECT_BY_ID =
            "SELECT " + PRODUCT_COLUMNS + " FROM products p WHERE p.product_id = ?";

    /**
     * Returns every product.
     *
     * @return all products, ordered by id
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Product> findAll() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL)) {
            return readList(statement);
        }
    }

    /**
     * Returns the products of one category.
     *
     * @param category the category to filter by
     * @return the matching products, ordered by id
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Product> findByCategory(Category category) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_CATEGORY)) {
            statement.setString(1, category.name());
            return readList(statement);
        }
    }

    /**
     * Returns the products whose name contains the given text (case-insensitive).
     * The characters {@code %} and {@code _} in the text are matched literally.
     *
     * @param text the text to look for
     * @return the matching products, ordered by id
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Product> searchByName(String text) throws SQLException {
        String escaped = text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_NAME)) {
            statement.setString(1, "%" + escaped + "%");
            statement.setString(2, "%" + escaped + "%");
            return readList(statement);
        }
    }

    /**
     * Finds one product by id.
     *
     * @param productId the product id
     * @return the product, or an empty optional if it does not exist
     * @throws SQLException if the database cannot be read
     */
    public Optional<Product> findById(int productId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setInt(1, productId);
            ArrayList<Product> list = readList(statement);
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
    }

    /**
     * Runs a prepared query and maps every row to a product.
     *
     * @param statement the prepared query, parameters already set
     * @return the products in the result
     * @throws SQLException if the query fails
     */
    private ArrayList<Product> readList(PreparedStatement statement) throws SQLException {
        ArrayList<Product> products = new ArrayList<>();
        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                products.add(mapRow(rs));
            }
        }
        return products;
    }

    /**
     * Builds a product from the current row. The row must contain {@link #PRODUCT_COLUMNS}.
     *
     * @param rs a result set positioned on a row
     * @return the product in that row
     * @throws SQLException if a column cannot be read
     */
    static Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("product_id"),
                rs.getString("name"),
                Category.valueOf(rs.getString("category")),
                rs.getBigDecimal("price"),
                ItemCondition.valueOf(rs.getString("item_condition")),
                rs.getBigDecimal("vat_rate"),
                rs.getInt("stock"),
                rs.getBigDecimal("avg_rating"),
                rs.getInt("rating_count"),
                rs.getInt("seller_id"));
    }

    /**
     * Creates a new product DAO.
     */
    public ProductDao() {
    }
}
