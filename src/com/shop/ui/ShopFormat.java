package com.shop.ui;

import com.shop.model.CartItem;
import com.shop.model.PriceSummary;
import com.shop.model.Product;
import com.shop.util.ConsoleUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared console output for the product, cart, checkout and history screens.
 */
final class ShopFormat {

    /**
     * Not meant to be created; all methods are static.
     */
    private ShopFormat() {
    }

    /**
     * Formats an amount of money, for example {@code 1899.90 TL}.
     *
     * @param amount the amount
     * @return the formatted text
     */
    static String money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " TL";
    }

    /**
     * Formats a VAT rate, for example {@code 20%}.
     *
     * @param rate the VAT rate in percent
     * @return the formatted text
     */
    static String percent(BigDecimal rate) {
        return rate.stripTrailingZeros().toPlainString() + "%";
    }

    /**
     * Prints a table of products.
     *
     * @param products the products to print
     */
    static void printProducts(List<Product> products) {
        String[] headers = {"ID", "Name", "Category", "Condition", "Price", "VAT",
            "Price incl. VAT", "Rating", "Stock"};
        List<String[]> rows = new ArrayList<>();
        for (Product p : products) {
            rows.add(new String[] {
                String.valueOf(p.getProductId()),
                p.getName(),
                p.getCategory().getDisplayName(),
                p.getCondition().getDisplayName(),
                money(p.getPrice()),
                percent(p.getVatRate()),
                money(p.getPriceWithVat()),
                rating(p),
                p.getStock() == 0 ? "Out of stock" : String.valueOf(p.getStock())
            });
        }
        ConsoleUtil.printTable(headers, rows);
    }

    /**
     * Prints a numbered table of cart items.
     *
     * @param items the cart items
     */
    static void printCart(List<CartItem> items) {
        String[] headers = {"#", "Product", "Unit price incl. VAT", "Qty", "Line total", "Note"};
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            Product p = item.getProduct();
            String note = p.hasStock(item.getQuantity()) ? ""
                    : (p.getStock() == 0 ? "Out of stock!" : "Only " + p.getStock() + " in stock!");
            rows.add(new String[] {
                String.valueOf(i + 1),
                p.getName(),
                money(p.getPriceWithVat()),
                String.valueOf(item.getQuantity()),
                money(item.getPaymentAmount()),
                note
            });
        }
        ConsoleUtil.printTable(headers, rows);
    }

    /**
     * Prints the price breakdown of a cart or order.
     *
     * @param summary the price breakdown
     */
    static void printSummary(PriceSummary summary) {
        System.out.println();
        System.out.println(line("Subtotal (excl. VAT):", money(summary.getSubtotal())));
        System.out.println(line("VAT:", money(summary.getVatTotal())));
        System.out.println(line("Shipping:",
                summary.isShippingFree() ? "FREE" : money(summary.getShippingFee())));
        if (summary.getDiscount().signum() > 0) {
            System.out.println(line("Coupon discount:", "-" + money(summary.getDiscount())));
        }
        System.out.println(ConsoleUtil.BOLD + line("TOTAL:", money(summary.getTotal()))
                + ConsoleUtil.RESET);
        if (summary.getAmountForFreeShipping().signum() > 0) {
            ConsoleUtil.info("Add " + money(summary.getAmountForFreeShipping())
                    + " more to get free shipping!");
        }
    }

    /**
     * Formats a product's rating, for example {@code 4.50 (12)}.
     *
     * @param p the product
     * @return the rating text, or "-" if the product has no ratings
     */
    private static String rating(Product p) {
        if (p.getRatingCount() == 0) {
            return "-";
        }
        return p.getAvgRating().setScale(2, RoundingMode.HALF_UP) + " (" + p.getRatingCount() + ")";
    }

    /**
     * Formats one line of the price breakdown with the amount right-aligned.
     *
     * @param label  the label
     * @param amount the amount text
     * @return the formatted line
     */
    private static String line(String label, String amount) {
        return String.format("  %-22s %16s", label, amount);
    }
}
