package com.shop.ui;

import com.shop.service.PendingUndo;
import com.shop.model.CategorySales;
import com.shop.model.Product;
import com.shop.model.SystemStats;
import com.shop.model.User;
import com.shop.service.AdminService;
import com.shop.service.ShopException;
import com.shop.util.ConsoleUtil;
import com.shop.util.InputHelper;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * The screens of the admin features: deciding about seller applications, looking at all users
 * and products, the system statistics, and taking the last decision back.
 * Each public method is one entry of the main menu. The screens only ask for input and
 * print results; the rules and the SQL live in {@link AdminService}.
 */
public class AdminMenu {

    /** The business rules for admins. */
    private final AdminService adminService = new AdminService();

    /**
     * Shows the pending seller applications and lets the admin approve or reject them
     * one by one. The screen stays open until the admin goes back.
     *
     * @param admin the logged-in admin
     */
    public void evaluateApplications(User admin) {
        while (true) {
            ConsoleUtil.clear();
            ConsoleUtil.header("Seller applications");
            ArrayList<User> applicants;
            try {
                applicants = adminService.listPendingApplications(admin);
            } catch (ShopException | SQLException e) {
                ConsoleUtil.error(e.getMessage());
                ConsoleUtil.pause();
                return;
            }
            if (applicants.isEmpty()) {
                ConsoleUtil.info("There are no pending applications.");
                ConsoleUtil.pause();
                return;
            }
            printUsers(applicants);
            System.out.println();
            int id = InputHelper.readInt("User ID to decide about (0 to go back): ", 0, Integer.MAX_VALUE);
            if (id == 0) {
                return;
            }
            User applicant = findInList(applicants, id);
            if (applicant == null) {
                ConsoleUtil.error("There is no pending application from a user with ID " + id + ".");
                ConsoleUtil.pause();
            } else {
                decide(admin, applicant);
            }
        }
    }

    /**
     * Prints every user in a table. The admin can only look at them.
     *
     * @param admin the logged-in admin
     */
    public void viewUsers(User admin) {
        ConsoleUtil.clear();
        ConsoleUtil.header("All users");
        try {
            ArrayList<User> users = adminService.listUsers(admin);
            printUsers(users);
            System.out.println();
            ConsoleUtil.info(users.size() + " users");
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Prints every product of every seller in a table. The admin can only look at them.
     *
     * @param admin the logged-in admin
     */
    public void viewProducts(User admin) {
        ConsoleUtil.clear();
        ConsoleUtil.header("All products");
        try {
            ArrayList<Product> products = adminService.listProducts(admin);
            if (products.isEmpty()) {
                ConsoleUtil.info("There are no products yet.");
            } else {
                ShopFormat.printProducts(products);
                System.out.println();
                ConsoleUtil.info(products.size() + " products");
            }
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Prints the statistics of the whole shop: users, orders, revenue and the sales per category.
     *
     * @param admin the logged-in admin
     */
    public void showStatistics(User admin) {
        ConsoleUtil.clear();
        ConsoleUtil.header("System statistics");
        try {
            SystemStats stats = adminService.getSystemStats(admin);
            System.out.println(statLine("Users:", String.valueOf(stats.getUserCount())));
            System.out.println(statLine("  Customers:", String.valueOf(stats.getCustomerCount())));
            System.out.println(statLine("  Sellers:", String.valueOf(stats.getSellerCount())));
            System.out.println(statLine("  Admins:", String.valueOf(stats.getAdminCount())));
            System.out.println(statLine("Pending applications:", String.valueOf(stats.getPendingApplications())));
            System.out.println(statLine("Orders:", String.valueOf(stats.getOrderCount())));
            System.out.println(statLine("Total paid by customers:", ShopFormat.money(stats.getTotalRevenue())));
            ConsoleUtil.info("  (includes shipping fees, coupon discounts are subtracted)");
            System.out.println();
            String[] headers = {"Category", "Units sold", "Goods sold (incl. VAT)"};
            List<String[]> rows = new ArrayList<>();
            for (CategorySales sales : stats.getCategorySales()) {
                rows.add(new String[] {
                    sales.getCategory().getDisplayName(),
                    String.valueOf(sales.getUnitsSold()),
                    ShopFormat.money(sales.getRevenueWithVat())
                });
            }
            ConsoleUtil.printTable(headers, rows);
            ConsoleUtil.info("Category figures count the goods only, without shipping or coupons.");
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Takes the admin's latest decision about a seller application back, after a confirmation.
     *
     * @param admin the logged-in admin
     */
    public void undoLastAction(User admin) {
        ConsoleUtil.clear();
        ConsoleUtil.header("Undo my last admin action");
        try {
            if (adminService.hasBlockedApprovals(admin)) {
                ConsoleUtil.warning("Approvals of sellers who already added products cannot be undone.");
            }
            PendingUndo last = adminService.findLastDecision(admin);
            if (last == null) {
                ConsoleUtil.info("There is nothing to undo.");
            } else {
                System.out.println("Last action: " + last.getDescription());
                System.out.println("Undoing it puts the application back to \"pending\".");
                if (InputHelper.readYesNo("Undo this action?")) {
                    adminService.undoLastDecision(admin, last.getLogId());
                    ConsoleUtil.success("Done. The application is pending again.");
                } else {
                    ConsoleUtil.info("Nothing was changed.");
                }
            }
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Asks whether to approve or reject one application and saves the decision.
     *
     * @param admin     the logged-in admin
     * @param applicant the customer who applied
     */
    private void decide(User admin, User applicant) {
        System.out.println();
        System.out.println("Applicant: " + applicant.getFullName() + " (" + applicant.getUsername() + ")");
        System.out.println("  1) Approve");
        System.out.println("  2) Reject");
        System.out.println("  0) Cancel");
        int choice = InputHelper.readInt("Your choice: ", 0, 2);
        if (choice == 0) {
            return;
        }
        boolean approve = choice == 1;
        String question = (approve ? "Approve" : "Reject") + " the application of "
                + applicant.getUsername() + "?";
        if (!InputHelper.readYesNo(question)) {
            ConsoleUtil.info("Nothing was changed.");
            ConsoleUtil.pause();
            return;
        }
        try {
            adminService.decide(admin, applicant.getUserId(), approve);
            if (approve) {
                ConsoleUtil.success(applicant.getUsername() + " is a seller now.");
            } else {
                ConsoleUtil.success("The application of " + applicant.getUsername()
                        + " was rejected.");
            }
        } catch (ShopException | SQLException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    /**
     * Prints a list of users as a table.
     *
     * @param users the users to print
     */
    private void printUsers(List<User> users) {
        String[] headers = {"ID", "User name", "Name", "Role", "Seller status", "Registered"};
        List<String[]> rows = new ArrayList<>();
        for (User u : users) {
            rows.add(new String[] {
                String.valueOf(u.getUserId()),
                u.getUsername(),
                u.getFullName(),
                u.getRole().name(),
                u.getSellerStatus().name(),
                shortDate(u.getCreatedAt())
            });
        }
        ConsoleUtil.printTable(headers, rows);
    }

    /**
     * Looks for a user with the given id in a list.
     *
     * @param users the list to search
     * @param id    the user id
     * @return the user, or {@code null} if the list has none with that id
     */
    private User findInList(ArrayList<User> users, int id) {
        for (User u : users) {
            if (u.getUserId() == id) {
                return u;
            }
        }
        return null;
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
        return String.format("  %-24s %s", label, value);
    }

    /**
     * Creates the admin menu.
     */
    public AdminMenu() {
    }
}
