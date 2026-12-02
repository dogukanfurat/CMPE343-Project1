package com.shop.ui;

import com.shop.model.Order;
import com.shop.model.OrderItem;
import com.shop.model.PriceSummary;
import com.shop.model.User;
import com.shop.service.OrderService;
import com.shop.util.ConsoleUtil;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen that lists the past orders of the logged-in customer.
 */
public class PurchaseHistoryMenu {

    /** Reads the purchase history. */
    private final OrderService orderService = new OrderService();

    /**
     * Shows the purchase history once.
     *
     * @param user the logged-in user
     */
    public void show(User user) {
        ConsoleUtil.clear();
        ConsoleUtil.header("My Purchase History");
        try {
            ArrayList<Order> orders = orderService.getPurchaseHistory(user);
            if (orders.isEmpty()) {
                ConsoleUtil.info("You have not bought anything yet.");
            }
            for (Order order : orders) {
                printOrder(order);
            }
            if (!orders.isEmpty()) {
                System.out.println();
                ConsoleUtil.info(orders.size() + " order(s) in total.");
            }
        } catch (SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Prints one order with its items and price breakdown.
     *
     * @param order the order to print
     */
    private void printOrder(Order order) {
        System.out.println();
        System.out.println(ConsoleUtil.BOLD + ConsoleUtil.CYAN + "Order #" + order.getOrderId()
                + "  |  " + order.getCreatedAt() + "  |  Cash on Delivery" + ConsoleUtil.RESET);
        String[] headers = {"Product", "Qty", "Unit price", "VAT", "Line total incl. VAT"};
        List<String[]> rows = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            rows.add(new String[] {
                item.getProductName(),
                String.valueOf(item.getQuantity()),
                ShopFormat.money(item.getUnitPrice()),
                ShopFormat.percent(item.getVatRate()),
                ShopFormat.money(item.getPaymentAmount())
            });
        }
        ConsoleUtil.printTable(headers, rows);
        ShopFormat.printSummary(new PriceSummary(order.getSubtotal(), order.getVatTotal(),
                order.getShippingFee(), order.getDiscount(), BigDecimal.ZERO));
    }

    /**
     * Creates a new purchase history screen.
     */
    public PurchaseHistoryMenu() {
    }
}
