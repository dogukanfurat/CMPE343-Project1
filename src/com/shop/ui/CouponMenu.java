package com.shop.ui;

import com.shop.model.Coupon;
import com.shop.model.Order;
import com.shop.model.User;
import com.shop.service.CouponService;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen that lists the coupons of the logged-in user.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class CouponMenu {

    /** Reads the user's coupons. */
    private final CouponService couponService = new CouponService();

    /**
     * Shows the user's coupons once: available ones first, then used ones.
     *
     * @param user the logged-in user
     */
    public void show(User user) {
        ConsoleUtil.clear();
        ConsoleUtil.header("My Coupons");
        try {
            ArrayList<Coupon> coupons = couponService.getAllCoupons(user);
            if (coupons.isEmpty()) {
                ConsoleUtil.info("You have no coupons yet. Orders with goods of at least "
                        + CouponService.MIN_GOODS_FOR_SPIN.stripTrailingZeros().toPlainString()
                        + " TL win a spin on the wheel!");
            } else {
                String[] headers = {"#", "Discount", "Usable on", "Status", "Won with"};
                List<String[]> rows = new ArrayList<>();
                int available = 0;
                for (int i = 0; i < coupons.size(); i++) {
                    Coupon coupon = coupons.get(i);
                    if (!coupon.isUsed()) {
                        available++;
                    }
                    rows.add(new String[] {
                        String.valueOf(i + 1),
                        coupon.getDescription(),
                        coupon.getRequirement(),
                        coupon.isUsed() ? "Used" : "Available",
                        coupon.getEarnedFromOrderId() == null ? "-"
                                : "Order #" + coupon.getEarnedFromOrderId()
                    });
                }
                ConsoleUtil.printTable(headers, rows);
                System.out.println();
                ConsoleUtil.info(available + " coupon(s) available. Use them at checkout.");
            }
        } catch (SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        offerWaitingSpin(user);
        ConsoleUtil.pause();
    }

    /**
     * Offers the spin of the oldest order that has not won its coupon yet.
     *
     * @param user the logged-in user
     */
    private void offerWaitingSpin(User user) {
        try {
            ArrayList<Order> waiting = couponService.getOrdersAwaitingSpin(user);
            if (waiting.isEmpty()) {
                return;
            }
            Order order = waiting.get(0);
            ConsoleUtil.warning("You have " + waiting.size() + " unused spin(s) from earlier orders.");
            if (InputHelper.readYesNo("Spin the wheel for order #" + order.getOrderId() + " now?")) {
                new WheelOfFortune().play(user, order);
            }
        } catch (SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
    }

    /**
     * Creates a new coupon screen.
     */
    public CouponMenu() {
    }
}