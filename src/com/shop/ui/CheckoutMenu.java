package com.shop.ui;

import java.math.BigDecimal;
import com.shop.model.CartItem;
import com.shop.model.Coupon;
import com.shop.model.Order;
import com.shop.model.PriceSummary;
import com.shop.model.User;
import com.shop.service.CartService;
import com.shop.service.CouponService;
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
    /** Reads the user's coupons. */
    private final CouponService couponService = new CouponService();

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
            Coupon coupon = chooseCoupon(user, cartService.calculate(items, null));
            PriceSummary summary = cartService.calculate(items, coupon);
            ShopFormat.printSummary(summary);
            System.out.println();
            ConsoleUtil.info("Payment method: Cash on Delivery");
            if (!InputHelper.readYesNo("Place the order?")) {
                ConsoleUtil.warning("Checkout cancelled. Your cart is unchanged.");
                ConsoleUtil.pause();
                return null;
            }
            order = orderService.checkout(user, coupon, summary.getTotal());
            ConsoleUtil.success("Order #" + order.getOrderId() + " placed. Please pay "
                    + ShopFormat.money(order.getTotal()) + " on delivery.");
            if (couponService.earnsSpin(order)) {
                new WheelOfFortune().play(user, order);
            } else {
                ConsoleUtil.info("Orders with goods of at least "
                        + ShopFormat.money(CouponService.MIN_GOODS_FOR_SPIN)
                        + " win a spin on the Wheel of Fortune.");
            }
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
     * Lets the user pick one of his/her unused coupons for this order.
     *
     * @param user the logged-in user
     * @param cart the price summary of the cart without a coupon
     * @return the chosen unused coupon, or {@code null} for none
     * @throws SQLException if the coupons cannot be read
     */
    private Coupon chooseCoupon(User user, PriceSummary cart) throws SQLException {
        ArrayList<Coupon> coupons = couponService.getUsableCoupons(user);
        if (coupons.isEmpty()) {
            return null;
        }
        System.out.println();
        ConsoleUtil.info("You have " + coupons.size() + " coupon(s):");
        for (int i = 0; i < coupons.size(); i++) {
            Coupon coupon = coupons.get(i);
            System.out.println("  " + (i + 1) + ") " + coupon.getDescription() + " ("
                    + coupon.getRequirement() + ")");
        }
        System.out.println("  0) Do not use a coupon");
        BigDecimal goods = cart.getSubtotal().add(cart.getVatTotal());
        while (true) {
            int choice = InputHelper.readInt("Coupon: ", 0, coupons.size());
            if (choice == 0) {
                return null;
            }
            Coupon coupon = coupons.get(choice - 1);
            if (coupon.isUsableFor(goods)) {
                return coupon;
            }
            ConsoleUtil.error("This coupon works on " + coupon.getRequirement()
                    + ". Your goods cost " + ShopFormat.money(goods) + ". Choose another or 0.");
        }
    }

    /**
     * Creates a new checkout screen.
     */
    public CheckoutMenu() {
    }
}