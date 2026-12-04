package com.shop.ui;

import com.shop.model.Category;
import com.shop.model.Product;
import com.shop.model.User;
import com.shop.service.CartService;
import com.shop.service.ProductService;
import com.shop.service.ProductSort;
import com.shop.service.ShopException;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Screens for listing products by category, searching by name, sorting
 * and adding products to the cart.
 */
public class ProductMenu {

    /** Listing, searching and sorting products. */
    private final ProductService productService = new ProductService();
    /** Adds products to the cart. */
    private final CartService cartService = new CartService();

    /**
     * Shows the product menu until the user goes back.
     *
     * @param user the logged-in user
     */
    public void show(User user) {
        while (true) {
            ConsoleUtil.clear();
            ConsoleUtil.header("Products");
            System.out.println("  1) List all products");
            System.out.println("  2) List products by category");
            System.out.println("  3) Search products by name");
            System.out.println("  0) Back");
            int choice = InputHelper.readInt("Your choice: ", 0, 3);
            try {
                switch (choice) {
                    case 0 -> {
                        return;
                    }
                    case 1 -> browse(user, productService.listAll(), "All products");
                    case 2 -> {
                        Category category = chooseCategory();
                        if (category != null) {
                            browse(user, productService.listByCategory(category),
                                    category.getDisplayName());
                        }
                    }
                    default -> {
                        String text = InputHelper.readLine("Product name contains (Enter to cancel): ");
                        if (!text.isEmpty()) {
                            browse(user, productService.searchByName(text),
                                    "Search results for \"" + text + "\"");
                        }
                    }
                }
            } catch (SQLException e) {
                ConsoleUtil.error(e.getMessage());
                ConsoleUtil.pause();
            }
        }
    }

    /**
     * Asks the user to pick a category.
     *
     * @return the chosen category, or {@code null} if the user cancelled
     */
    private Category chooseCategory() {
        Category[] categories = Category.values();
        System.out.println();
        for (int i = 0; i < categories.length; i++) {
            System.out.println("  " + (i + 1) + ") " + categories[i].getDisplayName());
        }
        System.out.println("  0) Cancel");
        int choice = InputHelper.readInt("Category: ", 0, categories.length);
        return choice == 0 ? null : categories[choice - 1];
    }

    /**
     * Shows a list of products and lets the user sort it or add a product to the cart.
     *
     * @param user     the logged-in user
     * @param products the products to show
     * @param title    the title of the list
     */
    private void browse(User user, ArrayList<Product> products, String title) {
        if (products.isEmpty()) {
            ConsoleUtil.warning("No products found.");
            ConsoleUtil.pause();
            return;
        }
        String sortedBy = "ID";
        while (true) {
            ConsoleUtil.clear();
            ConsoleUtil.header(title + " (" + products.size() + " products)");
            ConsoleUtil.info("Sorted by: " + sortedBy);
            ShopFormat.printProducts(products);
            System.out.println();
            System.out.println("  1) Sort");
            System.out.println("  2) Add a product to the cart");
            System.out.println("  0) Back");
            int choice = InputHelper.readInt("Your choice: ", 0, 2);
            if (choice == 0) {
                return;
            }
            if (choice == 1) {
                sortedBy = sort(products, sortedBy);
            } else {
                addToCart(user, products);
            }
        }
    }

    /**
     * Asks for a sort field and direction, then sorts the list.
     *
     * @param products the list to sort in place
     * @param current  the description of the present order
     * @return a description of the order after this step, for example "Price (descending)"
     */
    private String sort(ArrayList<Product> products, String current) {
        ProductSort[] fields = ProductSort.values();
        System.out.println();
        for (int i = 0; i < fields.length; i++) {
            System.out.println("  " + (i + 1) + ") " + fields[i].getDisplayName());
        }
        System.out.println("  0) Cancel");
        int choice = InputHelper.readInt("Sort by: ", 0, fields.length);
        if (choice == 0) {
            return current;
        }
        ProductSort field = fields[choice - 1];
        System.out.println("  1) Ascending");
        System.out.println("  2) Descending");
        System.out.println("  0) Cancel");
        int direction = InputHelper.readInt("Order: ", 0, 2);
        if (direction == 0) {
            return current;
        }
        boolean ascending = direction == 1;
        productService.sort(products, field, ascending);
        return field.getDisplayName() + (ascending ? " (ascending)" : " (descending)");
    }

    /**
     * Asks for a product from the list and a quantity, then adds it to the cart.
     *
     * @param user     the logged-in user
     * @param products the products currently shown
     */
    private void addToCart(User user, ArrayList<Product> products) {
        int id = InputHelper.readInt("Product ID (0 to cancel): ", 0, Integer.MAX_VALUE);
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
            ConsoleUtil.error("No product with ID " + id + " in this list.");
        } else if (product.getStock() == 0) {
            ConsoleUtil.error("\"" + product.getName() + "\" is out of stock.");
        } else {
            int quantity = InputHelper.readInt("Quantity (1-" + product.getStock() + ", 0 to cancel): ",
                    0, product.getStock());
            if (quantity == 0) {
                return;
            }
            try {
                cartService.addToCart(user, id, quantity);
                ConsoleUtil.success(quantity + " x " + product.getName() + " added to your cart.");
            } catch (ShopException | SQLException e) {
                ConsoleUtil.error(e.getMessage());
            }
        }
        ConsoleUtil.pause();
    }

    /**
     * Creates a new product screen.
     */
    public ProductMenu() {
    }
}
