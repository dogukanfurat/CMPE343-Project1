package com.shop.ui;

import com.shop.model.CartItem;
import com.shop.model.User;
import com.shop.service.CartService;
import com.shop.service.ShopException;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Screen that shows the shopping cart with its totals and lets the user
 * change quantities or remove items.
 */
public class CartMenu {

    /** Cart rules and price calculation. */
    private final CartService cartService = new CartService();

    /**
     * Shows the cart until the user goes back.
     *
     * @param user the logged-in user
     */
    public void show(User user) {
        while (true) {
            ConsoleUtil.clear();
            ConsoleUtil.header("My Shopping Cart");
            ArrayList<CartItem> items;
            try {
                items = cartService.getCart(user);
            } catch (SQLException e) {
                ConsoleUtil.error(e.getMessage());
                ConsoleUtil.pause();
                return;
            }
            if (items.isEmpty()) {
                ConsoleUtil.info("Your cart is empty. Add products from the product menu.");
                ConsoleUtil.pause();
                return;
            }
            ShopFormat.printCart(items);
            ShopFormat.printSummary(cartService.calculate(items, null));
            System.out.println();
            System.out.println("  1) Change quantity");
            System.out.println("  2) Remove an item");
            System.out.println("  0) Back");
            int choice = InputHelper.readInt("Your choice: ", 0, 2);
            if (choice == 0) {
                return;
            }
            int index = InputHelper.readInt("Item # (0 to cancel): ", 0, items.size());
            if (index == 0) {
                continue;
            }
            CartItem item = items.get(index - 1);
            int productId = item.getProduct().getProductId();
            try {
                if (choice == 1) {
                    int stock = item.getProduct().getStock();
                    if (stock == 0) {
                        throw new ShopException("This product is out of stock. Please remove it.");
                    }
                    int quantity = InputHelper.readInt("New quantity (1-" + stock + ", 0 to cancel): ",
                            0, stock);
                    if (quantity == 0) {
                        continue;
                    }
                    cartService.changeQuantity(user, productId, quantity);
                    ConsoleUtil.success("Quantity updated.");
                } else {
                    cartService.removeFromCart(user, productId);
                    ConsoleUtil.success(item.getProduct().getName() + " removed from your cart.");
                }
            } catch (ShopException | SQLException e) {
                ConsoleUtil.error(e.getMessage());
            }
            ConsoleUtil.pause();
        }
    }

    /**
     * Creates a new cart screen.
     */
    public CartMenu() {
    }
}
