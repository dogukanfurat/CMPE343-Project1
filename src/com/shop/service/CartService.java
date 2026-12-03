package com.shop.service;

import com.shop.dao.CartDao;
import com.shop.dao.ProductDao;
import com.shop.model.CartItem;
import com.shop.model.Coupon;
import com.shop.model.PriceSummary;
import com.shop.model.Product;
import com.shop.model.User;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Shopping cart rules and price calculation.
 *
 * <p>Price rule: subtotal + VAT + shipping fee - coupon discount.
 * Shipping costs {@link #SHIPPING_FEE} TL and is free when the goods
 * (prices with VAT, before the coupon) cost at least {@link #FREE_SHIPPING_THRESHOLD} TL.
 * The coupon discount is taken from the goods total, never from the shipping fee.</p>
 */
public class CartService {

    /** Shipping fee in TL for orders below the free-shipping threshold. */
    public static final BigDecimal SHIPPING_FEE = new BigDecimal("50.00");

    /** Goods total (with VAT) in TL from which shipping is free. */
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("500.00");

    /** Access to the cart table. */
    private final CartDao cartDao = new CartDao();
    /** Access to the products table. */
    private final ProductDao productDao = new ProductDao();

    /**
     * Returns the cart of a user with current prices and stock.
     *
     * @param user the logged-in user
     * @return the cart items
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<CartItem> getCart(User user) throws SQLException {
        return cartDao.findByUser(user.getUserId());
    }

    /**
     * Adds units of a product to the cart. If the product is already in the cart,
     * its quantity is increased. The total in the cart may not exceed the stock.
     *
     * @param user      the logged-in user
     * @param productId the product to add
     * @param quantity  how many units to add (at least 1)
     * @throws ShopException if the product does not exist or there is not enough stock
     * @throws SQLException  if the database cannot be used
     */
    public void addToCart(User user, int productId, int quantity)
            throws ShopException, SQLException {
        if (quantity < 1) {
            throw new ShopException("Quantity must be at least 1.");
        }
        Product product = productDao.findById(productId)
                .orElseThrow(() -> new ShopException("There is no product with id " + productId + "."));
        if (product.isOwnedBy(user.getUserId())) {
            throw new ShopException("You cannot buy your own product.");
        }
        int inCart = cartDao.getQuantity(user.getUserId(), productId);
        if (inCart + quantity > product.getStock()) {
            throw new ShopException(stockMessage(product, inCart));
        }
        cartDao.addOrIncrease(user.getUserId(), productId, quantity);
    }

    /**
     * Changes the quantity of a product that is already in the cart.
     *
     * @param user      the logged-in user
     * @param productId the product in the cart
     * @param quantity  the new quantity (at least 1)
     * @throws ShopException if the product is not in the cart or there is not enough stock
     * @throws SQLException  if the database cannot be used
     */
    public void changeQuantity(User user, int productId, int quantity)
            throws ShopException, SQLException {
        if (quantity < 1) {
            throw new ShopException("Quantity must be at least 1. Remove the item instead.");
        }
        if (cartDao.getQuantity(user.getUserId(), productId) == 0) {
            throw new ShopException("This product is not in your cart.");
        }
        Product product = productDao.findById(productId)
                .orElseThrow(() -> new ShopException("This product no longer exists."));
        if (quantity > product.getStock()) {
            throw new ShopException(stockMessage(product, 0));
        }
        cartDao.updateQuantity(user.getUserId(), productId, quantity);
    }

    /**
     * Removes a product from the cart.
     *
     * @param user      the logged-in user
     * @param productId the product to remove
     * @throws SQLException if the database cannot be changed
     */
    public void removeFromCart(User user, int productId) throws SQLException {
        cartDao.remove(user.getUserId(), productId);
    }

    /**
     * Calculates the price breakdown of a list of cart items.
     *
     * @param items  the items to price
     * @param coupon the coupon to apply, or {@code null} for none
     * @return the price breakdown
     */
    public PriceSummary calculate(List<CartItem> items, Coupon coupon) {
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2);
        BigDecimal vat = BigDecimal.ZERO.setScale(2);
        for (CartItem item : items) {
            subtotal = subtotal.add(item.getSubtotal());
            vat = vat.add(item.getVatTotal());
        }
        BigDecimal goods = subtotal.add(vat);

        BigDecimal shipping = SHIPPING_FEE;
        BigDecimal missing = FREE_SHIPPING_THRESHOLD.subtract(goods);
        if (items.isEmpty() || missing.signum() <= 0) {
            shipping = BigDecimal.ZERO.setScale(2);
            missing = BigDecimal.ZERO.setScale(2);
        }

        BigDecimal discount = BigDecimal.ZERO.setScale(2);
        if (coupon != null && !items.isEmpty()) {
            discount = coupon.calculateDiscount(goods).min(goods).setScale(2);
        }
        return new PriceSummary(subtotal, vat, shipping, discount, missing);
    }

    /**
     * Builds the message shown when the stock is too low.
     *
     * @param product the product
     * @param inCart  units of it already in the cart
     * @return the message for the user
     */
    private static String stockMessage(Product product, int inCart) {
        if (product.getStock() == 0) {
            return "\"" + product.getName() + "\" is out of stock.";
        }
        String message = "Only " + product.getStock() + " unit(s) of \"" + product.getName()
                + "\" in stock";
        if (inCart > 0) {
            message += " and you already have " + inCart + " in your cart";
        }
        return message + ".";
    }

    /**
     * Creates a new cart service.
     */
    public CartService() {
    }
}
