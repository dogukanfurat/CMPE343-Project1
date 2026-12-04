package com.shop.ui;

import com.shop.model.Product;
import com.shop.model.Rating;
import com.shop.model.User;
import com.shop.service.RatingService;
import com.shop.service.ShopException;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Screen for rating a product the user has bought.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public class RatingMenu {

    /** Rating rules. */
    private final RatingService ratingService = new RatingService();

    /**
     * Lists the products the user can rate, then asks for one product and a score.
     *
     * @param user the logged-in user
     */
    public void show(User user) {
        ConsoleUtil.clear();
        ConsoleUtil.header("Rate a Purchased Product");
        try {
            ArrayList<Product> products = ratingService.getRatableProducts(user);
            if (products.isEmpty()) {
                ConsoleUtil.info("There is nothing to rate. You can rate products after buying them,"
                        + " once per product.");
                ConsoleUtil.pause();
                return;
            }
            ShopFormat.printProducts(products);
            System.out.println();
            int id = InputHelper.readInt("Product ID to rate (0 to cancel): ", 0, Integer.MAX_VALUE);
            if (id == 0) {
                return;
            }
            Product product = null;
            for (Product p : products) {
                if (p.getProductId() == id) {
                    product = p;
                }
            }
            if (product == null) {
                ConsoleUtil.error("Product " + id + " is not in the list above.");
            } else {
                int score = InputHelper.readInt("Your score for \"" + product.getName() + "\" ("
                        + Rating.MIN_SCORE + "-" + Rating.MAX_SCORE + ", 0 to cancel): ",
                        0, Rating.MAX_SCORE);
                if (score == 0) {
                    return;
                }
                ratingService.rate(user, id, score);
                ConsoleUtil.success("Thank you! You rated \"" + product.getName() + "\" "
                        + score + "/" + Rating.MAX_SCORE + ".");
            }
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Creates a new rating screen.
     */
    public RatingMenu() {
    }
}