package com.shop.ui;

import com.shop.model.Category;
import com.shop.model.ItemCondition;
import com.shop.model.Product;
import com.shop.model.SaleRecord;
import com.shop.model.SellerStats;
import com.shop.model.User;
import com.shop.service.SellerService;
import com.shop.service.ShopException;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * The screens of the seller features: applying to become a seller, adding, updating and
 * deleting products, and looking at the sales history and the statistics.
 * Each public method is one entry of the main menu. The screens only ask for input and
 * print results; the rules and the SQL live in {@link SellerService}.
 */
public class SellerMenu {

    /** The business rules for sellers. */
    private final SellerService sellerService = new SellerService();

    /**
     * Lets a customer send a seller application. The admin approves or rejects it later.
     *
     * @param user the logged-in customer
     */
    public void applyForSeller(User user) {
        ConsoleUtil.clear();
        ConsoleUtil.header("Apply to become a seller");
        System.out.println("An admin will approve or reject your application.");
        System.out.println("Until then you can keep shopping as a customer.");
        System.out.println();
        if (InputHelper.readYesNo("Send your application?")) {
            try {
                sellerService.applyForSeller(user);
                ConsoleUtil.success("Your application was sent. Please wait for the admin's decision.");
            } catch (ShopException | SQLException e) {
                ConsoleUtil.error(e.getMessage());
            }
        } else {
            ConsoleUtil.info("Application cancelled.");
        }
        ConsoleUtil.pause();
    }

    /**
     * Asks for the details of a new product and saves it for the seller.
     *
     * @param user the logged-in seller
     */
    public void addProduct(User user) {
        ConsoleUtil.clear();
        ConsoleUtil.header("Add a product");
        String name = askName("Product name (0 to cancel): ");
        if (name.equals("0")) {
            return;
        }
        Category category = chooseCategory();
        if (category == null) {
            return;
        }
        BigDecimal price = askPrice("Price without VAT (TL): ");
        ItemCondition condition = chooseCondition();
        if (condition == null) {
            return;
        }
        BigDecimal vatRate = askVatRate("VAT rate in percent (for example 20): ");
        int stock = InputHelper.readInt("Units in stock: ", 0, SellerService.MAX_STOCK);

        System.out.println();
        System.out.println("  Name:       " + name);
        System.out.println("  Category:   " + category.getDisplayName());
        System.out.println("  Price:      " + ShopFormat.money(price) + " + " + ShopFormat.percent(vatRate) + " VAT");
        System.out.println("  Condition:  " + condition.getDisplayName());
        System.out.println("  Stock:      " + stock);
        if (!InputHelper.readYesNo("Add this product?")) {
            ConsoleUtil.info("Nothing was added.");
            ConsoleUtil.pause();
            return;
        }
        try {
            sellerService.addProduct(user, name, category, price, condition, vatRate, stock);
            ConsoleUtil.success("\"" + name + "\" was added to your products.");
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Shows the seller's own products and lets the seller change one of them.
     *
     * @param user the logged-in seller
     */
    public void updateProducts(User user) {
        while (true) {
            ArrayList<Product> products = loadOwnProducts(user, "Update my products");
            if (products == null || products.isEmpty()) {
                return;
            }
            int id = InputHelper.readInt("Product ID to update (0 to go back): ", 0, Integer.MAX_VALUE);
            if (id == 0) {
                return;
            }
            Product product = findInList(products, id);
            if (product == null) {
                ConsoleUtil.error("You have no product with ID " + id + ".");
                ConsoleUtil.pause();
            } else {
                editProduct(user, product);
            }
        }
    }

    /**
     * Shows the seller's own products and deletes the one the seller chooses,
     * after a confirmation.
     *
     * @param user the logged-in seller
     */
    public void deleteProduct(User user) {
        ArrayList<Product> products = loadOwnProducts(user, "Delete a product");
        if (products == null || products.isEmpty()) {
            return;
        }
        int id = InputHelper.readInt("Product ID to delete (0 to cancel): ", 0, Integer.MAX_VALUE);
        if (id == 0) {
            return;
        }
        Product product = findInList(products, id);
        if (product == null) {
            ConsoleUtil.error("You have no product with ID " + id + ".");
        } else if (InputHelper.readYesNo("Delete \"" + product.getName() + "\" for good?")) {
            try {
                sellerService.deleteProduct(user, id);
                ConsoleUtil.success("\"" + product.getName() + "\" was deleted.");
            } catch (ShopException | SQLException e) {
                ConsoleUtil.error(e.getMessage());
            }
        } else {
            ConsoleUtil.info("Nothing was deleted.");
        }
        ConsoleUtil.pause();
    }

    /**
     * Prints every sale of the seller's products, newest first, with the totals.
     *
     * @param user the logged-in seller
     */
    public void showSalesHistory(User user) {
        ConsoleUtil.clear();
        ConsoleUtil.header("Sales history of my products");
        try {
            ArrayList<SaleRecord> sales = sellerService.getSalesHistory(user);
            if (sales.isEmpty()) {
                ConsoleUtil.info("None of your products has been sold yet.");
            } else {
                String[] headers = {"Order", "Date", "Buyer", "Product", "Qty", "Unit price",
                    "VAT", "Line total (incl. VAT)"};
                List<String[]> rows = new ArrayList<>();
                int units = 0;
                BigDecimal total = BigDecimal.ZERO;
                for (SaleRecord sale : sales) {
                    rows.add(new String[] {
                        String.valueOf(sale.getOrderId()),
                        shortDate(sale.getCreatedAt()),
                        sale.getBuyerUsername(),
                        sale.getProductName(),
                        String.valueOf(sale.getQuantity()),
                        ShopFormat.money(sale.getUnitPrice()),
                        ShopFormat.percent(sale.getVatRate()),
                        ShopFormat.money(sale.getLineTotalWithVat())
                    });
                    units = units + sale.getQuantity();
                    total = total.add(sale.getLineTotalWithVat());
                }
                ConsoleUtil.printTable(headers, rows);
                System.out.println();
                System.out.println("  Units sold: " + units + "    Total: " + ShopFormat.money(total));
            }
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Prints the seller's statistics: products, orders, units sold, revenue and best seller.
     *
     * @param user the logged-in seller
     */
    public void showStatistics(User user) {
        ConsoleUtil.clear();
        ConsoleUtil.header("My seller statistics");
        try {
            SellerStats stats = sellerService.getStatistics(user);
            String best = stats.getBestSellerName() == null
                    ? "-" : stats.getBestSellerName() + " (" + stats.getBestSellerUnits() + " units)";
            System.out.println(statLine("Products listed:", String.valueOf(stats.getProductCount())));
            System.out.println(statLine("Products out of stock:", String.valueOf(stats.getOutOfStockCount())));
            System.out.println(statLine("Orders with my products:", String.valueOf(stats.getOrderCount())));
            System.out.println(statLine("Units sold:", String.valueOf(stats.getUnitsSold())));
            System.out.println(statLine("Revenue (excl. VAT):", ShopFormat.money(stats.getRevenueWithoutVat())));
            System.out.println(statLine("Revenue (incl. VAT):", ShopFormat.money(stats.getRevenueWithVat())));
            System.out.println(statLine("Best-selling product:", best));
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Shows one product's values and lets the seller change them one by one.
     * Every change is saved at once.
     *
     * @param user    the logged-in seller
     * @param product the product to change
     */
    private void editProduct(User user, Product product) {
        while (true) {
            ConsoleUtil.clear();
            ConsoleUtil.header("Update: " + product.getName());
            System.out.println("  1) Name:       " + product.getName());
            System.out.println("  2) Category:   " + product.getCategory().getDisplayName());
            System.out.println("  3) Price:      " + ShopFormat.money(product.getPrice()));
            System.out.println("  4) Condition:  " + product.getCondition().getDisplayName());
            System.out.println("  5) VAT rate:   " + ShopFormat.percent(product.getVatRate()));
            System.out.println("  6) Stock:      " + product.getStock());
            System.out.println("  0) Done");
            int choice = InputHelper.readInt("What do you want to change? ", 0, 6);
            if (choice == 0) {
                return;
            }
            if (choice == 1) {
                String name = askName("New name (0 to cancel): ");
                if (name.equals("0")) {
                    continue;
                }
                product.setName(name);
            } else if (choice == 2) {
                Category category = chooseCategory();
                if (category == null) {
                    continue;
                }
                product.setCategory(category);
            } else if (choice == 3) {
                product.setPrice(askPrice("New price without VAT (TL): "));
            } else if (choice == 4) {
                ItemCondition condition = chooseCondition();
                if (condition == null) {
                    continue;
                }
                product.setCondition(condition);
            } else if (choice == 5) {
                product.setVatRate(askVatRate("New VAT rate in percent: "));
            } else {
                product.setStock(InputHelper.readInt("New stock: ", 0, SellerService.MAX_STOCK));
            }
            try {
                sellerService.updateProduct(user, product);
                ConsoleUtil.success("Saved.");
            } catch (ShopException | SQLException e) {
                ConsoleUtil.error(e.getMessage());
                ConsoleUtil.pause();
                return;
            }
            ConsoleUtil.pause();
        }
    }

    /**
     * Loads and prints the seller's own products under a title.
     *
     * @param user  the logged-in seller
     * @param title the heading of the screen
     * @return the products, or {@code null} if they could not be loaded; an empty list
     *         means the seller has no products yet (a message was already printed)
     */
    private ArrayList<Product> loadOwnProducts(User user, String title) {
        ConsoleUtil.clear();
        ConsoleUtil.header(title);
        try {
            ArrayList<Product> products = sellerService.listOwnProducts(user);
            if (products.isEmpty()) {
                ConsoleUtil.info("You have no products yet. Add one first.");
                ConsoleUtil.pause();
            } else {
                ShopFormat.printProducts(products);
                System.out.println();
            }
            return products;
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
            ConsoleUtil.pause();
            return null;
        }
    }

    /**
     * Looks for a product with the given id in a list.
     *
     * @param products the list to search
     * @param id       the product id
     * @return the product, or {@code null} if the list has none with that id
     */
    private Product findInList(ArrayList<Product> products, int id) {
        for (Product p : products) {
            if (p.getProductId() == id) {
                return p;
            }
        }
        return null;
    }

    /**
     * Asks for a product name until it is valid. Typing 0 is allowed and means "cancel".
     *
     * @param prompt the question to print
     * @return the trimmed name, or "0"
     */
    private String askName(String prompt) {
        while (true) {
            String name = InputHelper.readLine(prompt);
            if (name.equals("0")) {
                return name;
            }
            String problem = SellerService.nameProblem(name);
            if (problem == null) {
                return name.trim();
            }
            ConsoleUtil.error(problem);
        }
    }

    /**
     * Asks for a price until it is valid.
     *
     * @param prompt the question to print
     * @return the price without VAT
     */
    private BigDecimal askPrice(String prompt) {
        while (true) {
            BigDecimal price = InputHelper.readDecimal(prompt, BigDecimal.ZERO);
            String problem = SellerService.priceProblem(price);
            if (problem == null) {
                return price;
            }
            ConsoleUtil.error(problem);
        }
    }

    /**
     * Asks for a VAT rate in percent until it is valid.
     *
     * @param prompt the question to print
     * @return the VAT rate
     */
    private BigDecimal askVatRate(String prompt) {
        while (true) {
            BigDecimal vatRate = InputHelper.readDecimal(prompt, BigDecimal.ZERO);
            String problem = SellerService.vatRateProblem(vatRate);
            if (problem == null) {
                return vatRate;
            }
            ConsoleUtil.error(problem);
        }
    }

    /**
     * Lets the seller pick a category from a numbered list.
     *
     * @return the chosen category, or {@code null} if the seller cancelled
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
     * Lets the seller pick the condition (new or second-hand) from a numbered list.
     *
     * @return the chosen condition, or {@code null} if the seller cancelled
     */
    private ItemCondition chooseCondition() {
        ItemCondition[] conditions = ItemCondition.values();
        System.out.println();
        for (int i = 0; i < conditions.length; i++) {
            System.out.println("  " + (i + 1) + ") " + conditions[i].getDisplayName());
        }
        System.out.println("  0) Cancel");
        int choice = InputHelper.readInt("Condition: ", 0, conditions.length);
        return choice == 0 ? null : conditions[choice - 1];
    }

    /**
     * Cuts a database time stamp such as "2026-12-03 23:11:09.0" to "2026-12-03 23:11:09".
     *
     * @param time the time stamp text from the database
     * @return the first 19 characters, or the whole text if it is shorter
     */
    private String shortDate(String time) {
        if (time != null && time.length() > 19) {
            return time.substring(0, 19);
        }
        return time;
    }

    /**
     * Formats one line of the statistics screen: a label and a value.
     *
     * @param label the name of the number
     * @param value the number as text
     * @return the formatted line
     */
    private String statLine(String label, String value) {
        return String.format("  %-26s %s", label, value);
    }

    /**
     * Creates the seller menu.
     */
    public SellerMenu() {
    }
}
