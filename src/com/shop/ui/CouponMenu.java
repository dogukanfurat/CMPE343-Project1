package com.shop.ui;

import com.shop.model.Coupon;
import com.shop.model.User;
import com.shop.service.CouponService;
import com.shop.util.ConsoleUtil;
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
                ConsoleUtil.info("You have no coupons yet. Complete a purchase to spin the wheel!");
            } else {
                String[] headers = {"#", "Discount", "Status", "Won with"};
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
        ConsoleUtil.pause();
    }

    /**
     * Creates a new coupon screen.
     */
    public CouponMenu() {
    }
}