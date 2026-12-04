package com.shop.service;

import com.shop.dao.CartDao;
import com.shop.dao.OrderDao;
import com.shop.model.CartItem;
import com.shop.model.Coupon;
import com.shop.model.Order;
import com.shop.model.OrderItem;
import com.shop.model.PriceSummary;
import com.shop.model.User;
import com.shop.util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Checkout (Cash on Delivery) and purchase history.
 */
public class OrderService {

    /** Largest amount the orders table can store. */
    private static final BigDecimal MAX_ORDER_TOTAL = new BigDecimal("99999999.99");

    /** Access to the cart table. */
    private final CartDao cartDao = new CartDao();
    /** Access to orders, order items and stock. */
    private final OrderDao orderDao = new OrderDao();
    /** Used for the price calculation. */
    private final CartService cartService = new CartService();

    /**
     * Turns the user's cart into an order, paid with Cash on Delivery.
     *
     * <p>Everything happens in one database transaction: the cart and its products are
     * locked, the stock is checked, the order and its items are saved, the stock is
     * decreased, the coupon (if any) is marked as used and the cart is emptied.
     * If any step fails, nothing is changed.</p>
     *
     * @param user   the logged-in user
     * @param coupon     an unused coupon of the user, or {@code null} for none
     * @param shownTotal the total the user agreed to pay
     * @return the saved order with its items
     * @throws ShopException if the cart is empty, stock is too low, the coupon cannot be used,
     *                       or the total is too high or not the agreed one
     * @throws SQLException  if the database fails; the transaction is rolled back
     */
    public Order checkout(User user, Coupon coupon, BigDecimal shownTotal)
            throws ShopException, SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Order order = placeOrder(connection, user, coupon);
                if (order.getTotal().compareTo(shownTotal) != 0) {
                    throw new ShopException("Your cart or a price changed. Please check out again.");
                }
                connection.commit();
                return order;
            } catch (ShopException | SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    /**
     * Returns the orders of a user with their items, newest first.
     *
     * @param user the logged-in user
     * @return the user's orders
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Order> getPurchaseHistory(User user) throws SQLException {
        return orderDao.findByUser(user.getUserId());
    }

    /**
     * Does the checkout steps on a connection with an open transaction.
     * The caller commits or rolls back.
     *
     * @param connection the connection with an open transaction
     * @param user       the logged-in user
     * @param coupon     the coupon to use, or {@code null}
     * @return the saved order with its items
     * @throws ShopException if a shop rule is broken
     * @throws SQLException  if the database fails
     */
    private Order placeOrder(Connection connection, User user, Coupon coupon)
            throws ShopException, SQLException {
        int userId = user.getUserId();
        ArrayList<CartItem> cart = cartDao.findByUserForUpdate(connection, userId);
        if (cart.isEmpty()) {
            throw new ShopException("Your cart is empty.");
        }
        checkStock(cart);

        Integer couponId = null;
        if (coupon != null) {
            if (coupon.getUserId() != userId
                    || !orderDao.markCouponUsed(connection, coupon.getCouponId(), userId)) {
                throw new ShopException("This coupon cannot be used (already used or not yours).");
            }
            couponId = coupon.getCouponId();
        }

        PriceSummary price = cartService.calculate(cart, coupon);
        if (coupon != null
                && !coupon.isUsableFor(price.getSubtotal().add(price.getVatTotal()))) {
            throw new ShopException("This coupon works on " + coupon.getRequirement() + ".");
        }
        if (price.getSubtotal().add(price.getVatTotal()).add(price.getShippingFee())
                .compareTo(MAX_ORDER_TOTAL) > 0) {
            throw new ShopException("The order total is too high. Please reduce the quantities.");
        }
        Order draft = new Order(0, userId, price.getSubtotal(), price.getVatTotal(),
                price.getShippingFee(), price.getDiscount(), price.getTotal(), couponId, null);
        int orderId = orderDao.insertOrder(connection, draft);

        Order saved = new Order(orderId, userId, price.getSubtotal(), price.getVatTotal(),
                price.getShippingFee(), price.getDiscount(), price.getTotal(), couponId,
                orderDao.findCreatedAt(connection, orderId));
        for (CartItem cartItem : cart) {
            OrderItem item = OrderItem.fromCartItem(cartItem);
            orderDao.insertItem(connection, orderId, item);
            if (!orderDao.decreaseStock(connection, item.getProductId(), item.getQuantity())) {
                throw new ShopException("Not enough stock left for \"" + item.getProductName() + "\".");
            }
            saved.addItem(item);
        }
        cartDao.clear(connection, userId);
        return saved;
    }

    /**
     * Checks that every cart item has enough stock and lists all problems at once.
     *
     * @param cart the locked cart items with current stock
     * @throws ShopException if at least one item has too little stock
     */
    private static void checkStock(ArrayList<CartItem> cart) throws ShopException {
        StringBuilder problems = new StringBuilder();
        for (CartItem item : cart) {
            if (!item.getProduct().hasStock(item.getQuantity())) {
                problems.append(System.lineSeparator()).append("  - ")
                        .append(item.getProduct().getName()).append(": ")
                        .append(item.getQuantity()).append(" in cart, ")
                        .append(item.getProduct().getStock()).append(" in stock");
            }
        }
        if (problems.length() > 0) {
            throw new ShopException("Not enough stock. Please update your cart:" + problems);
        }
    }

    /**
     * Creates a new order service.
     */
    public OrderService() {
    }
}
