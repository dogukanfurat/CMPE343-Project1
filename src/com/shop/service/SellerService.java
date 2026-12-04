package com.shop.service;

import com.shop.dao.ProductDao;
import com.shop.dao.SellerDao;
import com.shop.model.Category;
import com.shop.model.Customer;
import com.shop.model.ItemCondition;
import com.shop.model.Product;
import com.shop.model.Role;
import com.shop.model.SaleRecord;
import com.shop.model.SellerStats;
import com.shop.model.SellerStatus;
import com.shop.model.User;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Business rules for sellers: applying to become a seller, adding, changing and deleting
 * their own products, and reading their sales history and statistics.
 *
 * <p>The check methods ending in {@code Problem} return a short error text, or {@code null}
 * when the value is fine. The menus use them to ask again, and the service uses them
 * again before saving, so wrong values never reach the database.</p>
 */
public class SellerService {

    /** The longest product name the database column can hold. */
    public static final int MAX_NAME_LENGTH = 150;

    /** The largest price the database column (DECIMAL(10,2)) can hold. */
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    /** The largest VAT rate the database column (DECIMAL(4,2)) can hold. */
    private static final BigDecimal MAX_VAT_RATE = new BigDecimal("99.99");

    /** The largest stock a seller can enter. */
    public static final int MAX_STOCK = 1000000;

    /** Access to the seller-related tables. */
    private final SellerDao sellerDao = new SellerDao();

    /** Access to single products. */
    private final ProductDao productDao = new ProductDao();

    /**
     * Sends the seller application of a customer. The admin decides about it later.
     *
     * @param user the logged-in user who wants to become a seller
     * @throws ShopException if the user is not allowed to apply
     * @throws SQLException  if the database cannot be reached
     */
    public void applyForSeller(User user) throws ShopException, SQLException {
        if (!(user instanceof Customer) || !((Customer) user).canApplyForSeller()) {
            throw new ShopException("You cannot apply to become a seller.");
        }
        if (!sellerDao.applyForSeller(user.getUserId())) {
            throw new ShopException("Your application could not be saved. Please log in again.");
        }
        user.setSellerStatus(SellerStatus.PENDING);
    }

    /**
     * Returns the products that belong to the seller.
     *
     * @param seller the logged-in seller
     * @return the seller's own products
     * @throws ShopException if the user is not a seller
     * @throws SQLException  if the database cannot be read
     */
    public ArrayList<Product> listOwnProducts(User seller) throws ShopException, SQLException {
        requireSeller(seller);
        return sellerDao.findProductsBySeller(seller.getUserId());
    }

    /**
     * Adds a new product for the seller.
     *
     * @param seller    the logged-in seller
     * @param name      the product name
     * @param category  the product category
     * @param price     the price without VAT
     * @param condition new or second-hand
     * @param vatRate   the VAT rate in percent
     * @param stock     the number of units in stock
     * @throws ShopException if the user is not a seller or a value is not valid
     * @throws SQLException  if the product cannot be saved
     */
    public void addProduct(User seller, String name, Category category, BigDecimal price,
                           ItemCondition condition, BigDecimal vatRate, int stock)
            throws ShopException, SQLException {
        requireSeller(seller);
        checkAll(name, price, vatRate, stock);
        sellerDao.insertProduct(seller.getUserId(), name.trim(), category, price, condition,
                vatRate, stock);
    }

    /**
     * Saves the changed values of one of the seller's products.
     *
     * @param seller  the logged-in seller
     * @param product the product with its new values
     * @throws ShopException if the user is not a seller, a value is not valid,
     *                       or the product belongs to someone else
     * @throws SQLException  if the product cannot be saved
     */
    public void updateProduct(User seller, Product product) throws ShopException, SQLException {
        requireSeller(seller);
        if (!product.isOwnedBy(seller.getUserId())) {
            throw new ShopException("You can change only your own products.");
        }
        checkAll(product.getName(), product.getPrice(), product.getVatRate(), product.getStock());
        Optional<Product> saved = productDao.findById(product.getProductId());
        if (saved.isPresent() && saved.get().getCategory() != product.getCategory()
                && sellerDao.hasBeenOrdered(product.getProductId())) {
            throw new ShopException("The category of a product that was already bought "
                    + "cannot be changed, because it would change the old statistics.");
        }
        if (!sellerDao.updateProduct(product, seller.getUserId())) {
            throw new ShopException("The product could not be updated.");
        }
    }

    /**
     * Deletes one of the seller's products. A product that was already bought cannot be
     * deleted, because the old orders refer to it; the seller can set its stock to 0 instead.
     *
     * @param seller    the logged-in seller
     * @param productId the product to delete
     * @throws ShopException if the user is not a seller, the product does not exist,
     *                       the product belongs to someone else, or it was already bought
     * @throws SQLException  if the product cannot be deleted
     */
    public void deleteProduct(User seller, int productId) throws ShopException, SQLException {
        requireSeller(seller);
        Optional<Product> product = productDao.findById(productId);
        if (product.isEmpty()) {
            throw new ShopException("There is no product with ID " + productId + ".");
        }
        if (!product.get().isOwnedBy(seller.getUserId())) {
            throw new ShopException("You can delete only your own products.");
        }
        if (sellerDao.hasBeenOrdered(productId)) {
            throw new ShopException("This product was already bought, so it cannot be deleted. "
                    + "You can set its stock to 0 instead.");
        }
        if (!sellerDao.deleteProduct(productId, seller.getUserId())) {
            throw new ShopException("The product could not be deleted.");
        }
    }

    /**
     * Returns the sales of the seller's products, newest first.
     *
     * @param seller the logged-in seller
     * @return the sales history
     * @throws ShopException if the user is not a seller
     * @throws SQLException  if the database cannot be read
     */
    public ArrayList<SaleRecord> getSalesHistory(User seller) throws ShopException, SQLException {
        requireSeller(seller);
        return sellerDao.findSales(seller.getUserId());
    }

    /**
     * Returns the statistics of the seller.
     *
     * @param seller the logged-in seller
     * @return the seller's statistics
     * @throws ShopException if the user is not a seller
     * @throws SQLException  if the database cannot be read
     */
    public SellerStats getStatistics(User seller) throws ShopException, SQLException {
        requireSeller(seller);
        return sellerDao.findStats(seller.getUserId());
    }

    /**
     * Checks a product name.
     *
     * @param name the text typed by the seller
     * @return an error text, or {@code null} if the name is fine
     */
    public static String nameProblem(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "The product name cannot be empty.";
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            return "The product name can have at most " + MAX_NAME_LENGTH + " characters.";
        }
        if (name.codePoints().anyMatch(SellerService::isHiddenCharacter)) {
            return "The product name cannot contain tabs, control or invisible characters.";
        }
        if (name.codePoints().noneMatch(Character::isLetterOrDigit)) {
            return "The product name needs at least one letter or digit.";
        }
        return null;
    }

    /**
     * Tells whether a character could damage the screen or hide in a name.
     *
     * @param codePoint the character
     * @return {@code true} for control, formatting, separator-line and undefined characters
     */
    private static boolean isHiddenCharacter(int codePoint) {
        int type = Character.getType(codePoint);
        return type == Character.CONTROL || type == Character.FORMAT
                || type == Character.PRIVATE_USE || type == Character.SURROGATE
                || type == Character.UNASSIGNED || type == Character.LINE_SEPARATOR
                || type == Character.PARAGRAPH_SEPARATOR;
    }

    /**
     * Checks a price without VAT. It must be greater than 0 and have at most 2 decimal places.
     *
     * @param price the price typed by the seller
     * @return an error text, or {@code null} if the price is fine
     */
    public static String priceProblem(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            return "The price must be greater than 0.";
        }
        if (price.stripTrailingZeros().scale() > 2) {
            return "The price can have at most 2 decimal places.";
        }
        if (price.compareTo(MAX_PRICE) > 0) {
            return "The price cannot be greater than " + MAX_PRICE.toPlainString() + ".";
        }
        return null;
    }

    /**
     * Checks a VAT rate in percent. It must be between 0 and 99.99 with at most 2 decimal places.
     *
     * @param vatRate the rate typed by the seller
     * @return an error text, or {@code null} if the rate is fine
     */
    public static String vatRateProblem(BigDecimal vatRate) {
        if (vatRate == null || vatRate.signum() < 0) {
            return "The VAT rate cannot be negative.";
        }
        if (vatRate.stripTrailingZeros().scale() > 2) {
            return "The VAT rate can have at most 2 decimal places.";
        }
        if (vatRate.compareTo(MAX_VAT_RATE) > 0) {
            return "The VAT rate cannot be greater than " + MAX_VAT_RATE.toPlainString() + ".";
        }
        return null;
    }

    /**
     * Checks the number of units in stock.
     *
     * @param stock the number typed by the seller
     * @return an error text, or {@code null} if the stock is fine
     */
    public static String stockProblem(int stock) {
        if (stock < 0 || stock > MAX_STOCK) {
            return "The stock must be between 0 and " + MAX_STOCK + ".";
        }
        return null;
    }

    /**
     * Throws an exception if the user is not a seller.
     *
     * @param user the user to check
     * @throws ShopException if the user's role is not SELLER (also in the database)
     * @throws SQLException  if the role cannot be read from the database
     */
    private void requireSeller(User user) throws ShopException, SQLException {
        if (user.getRole() != Role.SELLER) {
            throw new ShopException("Only sellers can do this.");
        }
        // The role of the logged-in object can be old (an admin may have undone the approval).
        if (!Role.SELLER.name().equals(sellerDao.findRole(user.getUserId()))) {
            throw new ShopException("You are not a seller any more. Please log in again.");
        }
    }

    /**
     * Checks all product values and throws an exception for the first wrong one.
     *
     * @param name    the product name
     * @param price   the price without VAT
     * @param vatRate the VAT rate in percent
     * @param stock   the number of units in stock
     * @throws ShopException if one of the values is not valid
     */
    private void checkAll(String name, BigDecimal price, BigDecimal vatRate, int stock)
            throws ShopException {
        String problem = nameProblem(name);
        if (problem == null) {
            problem = priceProblem(price);
        }
        if (problem == null) {
            problem = vatRateProblem(vatRate);
        }
        if (problem == null) {
            problem = stockProblem(stock);
        }
        if (problem != null) {
            throw new ShopException(problem);
        }
    }

    /**
     * Creates a seller service.
     */
    public SellerService() {
    }
}
