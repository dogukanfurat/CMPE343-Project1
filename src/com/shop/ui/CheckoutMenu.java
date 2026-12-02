package com.shop.ui;

import com.shop.model.CartItem;
import com.shop.model.Coupon;
import com.shop.model.Order;
import com.shop.model.User;
import com.shop.service.CartService;
import com.shop.service.OrderService;
import com.shop.service.ShopException;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Checkout screen: shows the final price and places the order with Cash on Delivery.
 */
public class CheckoutMenu {

    /** Cart rules and price calculation. */
    private final CartService cartService = new CartService();
    /** Places the order. */
    private final OrderService orderService = new OrderService();

    /**
     * Shows the checkout screen once.
     *
     * @param user the logged-in user
     * @return the placed order, or {@code null} if no order was placed
     */
    public Order show(User user) {
        ConsoleUtil.clear();
        ConsoleUtil.header("Checkout");
        Order order = null;
        try {
            ArrayList<CartItem> items = cartService.getCart(user);
            if (items.isEmpty()) {
                ConsoleUtil.info("Your cart is empty. Add products before checking out.");
                ConsoleUtil.pause();
                return null;
            }
            ShopFormat.printCart(items);
            Coupon coupon = chooseCoupon(user);
            ShopFormat.printSummary(cartService.calculate(items, coupon));
            System.out.println();
            ConsoleUtil.info("Payment method: Cash on Delivery");
            if (!InputHelper.readYesNo("Place the order?")) {
                ConsoleUtil.warning("Checkout cancelled. Your cart is unchanged.");
                ConsoleUtil.pause();
                return null;
            }
            order = orderService.checkout(user, coupon);
            ConsoleUtil.success("Order #" + order.getOrderId() + " placed. Please pay "
                    + ShopFormat.money(order.getTotal()) + " on delivery.");
        } catch (ShopException e) {
            ConsoleUtil.error(e.getMessage());
            ConsoleUtil.info("Nothing was charged and your cart is unchanged.");
        } catch (SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
        return order;
    }

    /**
     * Lets the user pick a coupon for this order.
     * Coupon selection belongs to the coupons task (PLAN.md section 6);
     * until it is added, no coupon is used.
     *
     * @param user the logged-in user
     * @return the chosen unused coupon, or {@code null} for none
     */
    private Coupon chooseCoupon(User user) {
        return null;
    }

    /**
     * Creates a new checkout screen.
     */
    public CheckoutMenu() {
    }
}
