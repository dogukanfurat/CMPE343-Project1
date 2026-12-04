package com.shop.ui;

import com.shop.model.Coupon;
import com.shop.model.Order;
import com.shop.model.User;
import com.shop.service.CouponService;
import com.shop.service.ShopException;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.sql.SQLException;

/**
 * The wheel of fortune shown after a completed purchase. The customer spins it
 * once per order; the pointer runs over the slices, slows down and stops on the prize.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class WheelOfFortune {

    /** Full rounds the pointer makes before it starts to stop. */
    private static final int ROUNDS = 3;
    /** Wait between two steps at the start of the spin, in milliseconds. */
    private static final int FIRST_DELAY_MS = 40;
    /** Extra wait added for each step, so the wheel slows down. */
    private static final int DELAY_STEP_MS = 7;

    /** Coupon rules and the wheel itself. */
    private final CouponService couponService = new CouponService();

    /**
     * Lets the user spin the wheel for an order and shows the prize.
     * Errors are shown as messages; they never stop the application.
     *
     * @param user  the logged-in user
     * @param order the order that was just completed
     */
    public void play(User user, Order order) {
        System.out.println();
        ConsoleUtil.header("Wheel of Fortune");
        printSlices();
        InputHelper.readLine("Press Enter to spin the wheel...");
        try {
            int winner = couponService.spin();
            Coupon coupon = couponService.awardPrize(user, order, winner);
            animate(winner);
            System.out.println();
            ConsoleUtil.success("You won: " + coupon.getDescription()
                    + "! Use it at a later checkout (" + coupon.getRequirement() + ").");
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
            ConsoleUtil.info("If you did not get a coupon, you can spin later from \"My coupons\".");
        }
    }

    /**
     * Prints all slices of the wheel, so the user sees what can be won.
     */
    private void printSlices() {
        String line = " ";
        for (int i = 0; i < couponService.getSliceCount(); i++) {
            line = line + " [" + couponService.getSliceLabel(i) + "]";
        }
        ConsoleUtil.info(line);
        System.out.println();
    }

    /**
     * Moves the pointer over the slices, slower and slower, until it stops on the winner.
     *
     * @param winner the index of the winning slice
     */
    private void animate(int winner) {
        int slices = couponService.getSliceCount();
        int width = 0;
        for (int i = 0; i < slices; i++) {
            width = Math.max(width, couponService.getSliceLabel(i).length());
        }
        int lastStep = ROUNDS * slices + winner;
        for (int step = 0; step <= lastStep; step++) {
            String label = couponService.getSliceLabel(step % slices);
            while (label.length() < width) {
                label = label + " ";
            }
            String color = step == lastStep ? ConsoleUtil.GREEN : ConsoleUtil.YELLOW;
            System.out.print("\r  >>> " + color + ConsoleUtil.BOLD + label + ConsoleUtil.RESET + " <<<");
            System.out.flush();
            sleep(FIRST_DELAY_MS + step * DELAY_STEP_MS);
        }
        System.out.println();
    }

    /**
     * Waits for the given time. If the thread is interrupted, the wait ends early
     * and the interrupt flag is restored.
     *
     * @param millis how long to wait, in milliseconds
     */
    private static void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Creates a new wheel screen.
     */
    public WheelOfFortune() {
    }
}