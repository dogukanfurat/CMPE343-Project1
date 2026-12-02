package com.shop.service;

import com.shop.dao.ProductDao;
import com.shop.model.Category;
import com.shop.model.Product;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Listing, searching and sorting products.
 */
public class ProductService {

    /** Access to the products table. */
    private final ProductDao productDao = new ProductDao();

    /**
     * Returns every product.
     *
     * @return all products
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Product> listAll() throws SQLException {
        return productDao.findAll();
    }

    /**
     * Returns the products of one category.
     *
     * @param category the category
     * @return the products in that category
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Product> listByCategory(Category category) throws SQLException {
        return productDao.findByCategory(category);
    }

    /**
     * Returns the products whose name contains the given text, ignoring case.
     *
     * @param text the text to search for; surrounding spaces are ignored
     * @return the matching products
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Product> searchByName(String text) throws SQLException {
        return productDao.searchByName(text.trim());
    }

    /**
     * Finds a product by id.
     *
     * @param productId the product id
     * @return the product, or empty if it does not exist
     * @throws SQLException if the database cannot be read
     */
    public Optional<Product> findById(int productId) throws SQLException {
        return productDao.findById(productId);
    }

    /**
     * Sorts a list of products in place.
     *
     * @param products  the list to sort
     * @param field     the field to sort by
     * @param ascending {@code true} for ascending, {@code false} for descending
     */
    public void sort(List<Product> products, ProductSort field, boolean ascending) {
        products.sort(field.comparator(ascending));
    }

    /**
     * Creates a new product service.
     */
    public ProductService() {
    }
}
