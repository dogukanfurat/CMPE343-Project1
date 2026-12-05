package com.shop.service;

import com.shop.dao.CouponDao;
import com.shop.dao.OrderDao;
import com.shop.model.Coupon;
import com.shop.model.Order;
import com.shop.model.User;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Coupon rules: after every completed purchase whose goods cost at least
 * {@link #MIN_GOODS_FOR_SPIN} TL (with VAT, before any coupon), the customer spins a
 * wheel of fortune once and wins one coupon. Every slice of the wheel has the same chance.
 * A coupon gives either a percentage or a fixed amount off and can be used once.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class CouponService {

    /** Smallest goods total (with VAT, before any coupon) in TL that earns a spin. */
    public static final BigDecimal MIN_GOODS_FOR_SPIN = new BigDecimal("150.00");

    /** Type of the coupon on each slice of the wheel. */
    private static final String[] SLICE_TYPES = {
        "PERCENT", "FIXED", "PERCENT", "FIXED", "PERCENT", "FIXED", "PERCENT", "FIXED"
    };

    /** Value of the coupon on each slice: a percentage or an amount in TL. */
    private static final int[] SLICE_VALUES = {5, 25, 10, 50, 15, 75, 20, 100};

    /** Random numbers for the wheel (the same class as in the course's dice examples). */
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Access to the orders, to find spins that were not used yet. */
    private final OrderDao orderDao = new OrderDao();
    /** Access to the coupons table. */
    private final CouponDao couponDao = new CouponDao();

    /**
     * Returns the number of slices on the wheel.
     *
     * @return the slice count
     */
    public int getSliceCount() {
        return SLICE_VALUES.length;
    }

    /**
     * Returns the text written on a slice, e.g. "10% off" or "50 TL off".
     *
     * @param index the slice index, from 0 to {@link #getSliceCount()} - 1
     * @return the text of the slice
     */
    public String getSliceLabel(int index) {
        return prizeCoupon(index, 0, null).getDescription();
    }

    /**
     * Spins the wheel: picks a slice at random, every slice with the same chance.
     *
     * @return the index of the winning slice
     */
    public int spin() {
        return RANDOM.nextInt(SLICE_VALUES.length);
    }

    /**
     * Gives the user the coupon of the winning slice for one order and saves it.
     *
     * @param user       the logged-in user
     * @param order      the completed order that gives the right to spin
     * @param sliceIndex the winning slice, as returned by {@link #spin()}
     * @return the saved coupon, with its database id
     * @throws ShopException if the order is not the user's, is too small for a spin,
     *                       or its coupon was already won
     * @throws SQLException  if the database cannot be used
     */
    public Coupon awardPrize(User user, Order order, int sliceIndex)
            throws ShopException, SQLException {
        if (order.getUserId() != user.getUserId()) {
            throw new ShopException("This order does not belong to you.");
        }
        if (!earnsSpin(order)) {
            throw new ShopException("Only orders with goods of at least "
                    + MIN_GOODS_FOR_SPIN.stripTrailingZeros().toPlainString() + " TL earn a spin.");
        }
        if (couponDao.existsForOrder(order.getOrderId())) {
            throw new ShopException("You have already won a coupon with this order.");
        }
        Coupon prize = prizeCoupon(sliceIndex, user.getUserId(), order.getOrderId());
        int couponId = couponDao.insert(prize);
        return Coupon.create(prize.getTypeCode(), couponId, user.getUserId(), prize.getValue(),
                false, order.getOrderId());
    }

    /**
     * Tells whether an order is big enough to earn a spin.
     * The goods total (subtotal + VAT, before any coupon) must be at least
     * {@link #MIN_GOODS_FOR_SPIN}.
     *
     * @param order the order
     * @return {@code true} if the order earns a spin
     */
    public boolean earnsSpin(Order order) {
        BigDecimal goods = order.getSubtotal().add(order.getVatTotal());
        return goods.compareTo(MIN_GOODS_FOR_SPIN) >= 0;
    }

    /**
     * Returns the orders of the user that earn a spin but have not been used for one yet,
     * oldest first. This happens if the application was closed or the database failed
     * before the spin.
     *
     * @param user the logged-in user
     * @return the orders still waiting for their coupon
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Order> getOrdersAwaitingSpin(User user) throws SQLException {
        ArrayList<Order> waiting = new ArrayList<>();
        for (Order order : orderDao.findByUser(user.getUserId())) {
            if (earnsSpin(order) && !couponDao.existsForOrder(order.getOrderId())) {
                waiting.add(0, order);
            }
        }
        return waiting;
    }

    /**
     * Returns every coupon of the user, unused ones first.
     *
     * @param user the logged-in user
     * @return the user's coupons
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Coupon> getAllCoupons(User user) throws SQLException {
        return couponDao.findAllByUser(user.getUserId());
    }

    /**
     * Returns the coupons the user can still use at checkout.
     *
     * @param user the logged-in user
     * @return the unused coupons
     * @throws SQLException if the database cannot be read
     */
    public ArrayList<Coupon> getUsableCoupons(User user) throws SQLException {
        return couponDao.findUnusedByUser(user.getUserId());
    }

    /**
     * Builds the (not yet saved) coupon of a slice.
     *
     * @param index   the slice index
     * @param userId  the owner of the coupon
     * @param orderId the order that won it, or {@code null}
     * @return the coupon of that slice
     * @throws IllegalArgumentException if the index is outside the wheel
     */
    private static Coupon prizeCoupon(int index, int userId, Integer orderId) {
        if (index < 0 || index >= SLICE_VALUES.length) {
            throw new IllegalArgumentException("There is no slice " + index + " on the wheel.");
        }
        return Coupon.create(SLICE_TYPES[index], 0, userId,
                BigDecimal.valueOf(SLICE_VALUES[index]), false, orderId);
    }

    /**
     * Creates a new coupon service.
     */
    public CouponService() {
    }
}