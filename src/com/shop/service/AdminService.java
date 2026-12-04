package com.shop.service;

import com.shop.dao.AdminDao;
import com.shop.dao.ProductDao;
import com.shop.model.Product;
import com.shop.model.Role;
import com.shop.model.SystemStats;
import com.shop.model.UndoRecord;
import com.shop.model.User;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Business rules for the admin: deciding about seller applications, looking at all users and
 * products (read-only), the system statistics, and taking the admin's own decisions back.
 * Every method first checks that the logged-in user really is an admin.
 */
public class AdminService {

    /** Access to users, decisions, statistics and the undo log. */
    private final AdminDao adminDao = new AdminDao();

    /** Access to the products. */
    private final ProductDao productDao = new ProductDao();

    /**
     * Returns the customers whose seller application waits for a decision.
     *
     * @param admin the logged-in admin
     * @return the applicants, the oldest registration first
     * @throws ShopException if the user is not an admin
     * @throws SQLException  if the database cannot be read
     */
    public ArrayList<User> listPendingApplications(User admin) throws ShopException, SQLException {
        requireAdmin(admin);
        return adminDao.findPendingApplicants();
    }

    /**
     * Approves or rejects the seller application of a customer. The decision is written to
     * the undo log, so the admin can take it back later.
     *
     * @param admin       the logged-in admin
     * @param applicantId the customer who applied
     * @param approve     {@code true} to approve, {@code false} to reject
     * @throws ShopException if the user is not an admin or the application is not pending
     * @throws SQLException  if the decision cannot be saved
     */
    public void decide(User admin, int applicantId, boolean approve)
            throws ShopException, SQLException {
        requireAdmin(admin);
        if (!adminDao.decide(admin.getUserId(), applicantId, approve)) {
            throw new ShopException("This application is not pending any more.");
        }
    }

    /**
     * Returns all users.
     *
     * @param admin the logged-in admin
     * @return every user, ordered by id
     * @throws ShopException if the user is not an admin
     * @throws SQLException  if the database cannot be read
     */
    public ArrayList<User> listUsers(User admin) throws ShopException, SQLException {
        requireAdmin(admin);
        return adminDao.findAllUsers();
    }

    /**
     * Returns all products of all sellers. The admin can only look at them.
     *
     * @param admin the logged-in admin
     * @return every product
     * @throws ShopException if the user is not an admin
     * @throws SQLException  if the database cannot be read
     */
    public ArrayList<Product> listProducts(User admin) throws ShopException, SQLException {
        requireAdmin(admin);
        return productDao.findAll();
    }

    /**
     * Returns the statistics of the whole shop.
     *
     * @param admin the logged-in admin
     * @return the system statistics
     * @throws ShopException if the user is not an admin
     * @throws SQLException  if the database cannot be read
     */
    public SystemStats getSystemStats(User admin) throws ShopException, SQLException {
        requireAdmin(admin);
        return adminDao.findSystemStats();
    }

    /**
     * Describes the decision that an undo would take back now.
     *
     * @param admin the logged-in admin
     * @return the decision with its sentence, or {@code null} if nothing can be undone
     * @throws ShopException if the user is not an admin
     * @throws SQLException  if the database cannot be read
     */
    public PendingUndo findLastDecision(User admin) throws ShopException, SQLException {
        requireAdmin(admin);
        UndoRecord record = adminDao.findLastUndoable(admin.getUserId());
        if (record == null) {
            return null;
        }
        return new PendingUndo(record.getLogId(), describe(record), false);
    }

    /**
     * Tells whether some approvals are skipped by undo, because the seller already has products.
     *
     * @param admin the logged-in admin
     * @return {@code true} if there is such an approval
     * @throws ShopException if the user is not an admin
     * @throws SQLException  if the database cannot be read
     */
    public boolean hasBlockedApprovals(User admin) throws ShopException, SQLException {
        requireAdmin(admin);
        return adminDao.hasBlockedApprovals(admin.getUserId());
    }

    /**
     * Takes the admin's latest decision back. The applicant returns to "application pending".
     * Approvals of sellers who already added products are skipped.
     *
     * @param admin the logged-in admin
     * @param logId the decision the admin confirmed, from {@link #findLastDecision}
     * @return a short sentence that tells what was undone
     * @throws ShopException if the user is not an admin, the confirmed decision is not the
     *                       latest one any more, or it cannot be undone
     * @throws SQLException  if the undo cannot be saved
     */
    public String undoLastDecision(User admin, int logId) throws ShopException, SQLException {
        requireAdmin(admin);
        UndoRecord record = adminDao.findLastUndoable(admin.getUserId());
        if (record == null || record.getLogId() != logId) {
            throw new ShopException("Your list of actions changed in the meantime. Nothing was undone.");
        }
        String text = describe(record);
        if (!adminDao.undoDecision(admin.getUserId(), record)) {
            throw new ShopException("The decision cannot be undone: the user's status has "
                    + "changed since then. It was removed from the undo list.");
        }
        return text;
    }

    /**
     * Writes a short English sentence about a decision, for example
     * "Approved the seller application of 'cust'".
     *
     * @param record the decision
     * @return the sentence
     * @throws SQLException if the user name cannot be read
     */
    private String describe(UndoRecord record) throws SQLException {
        String username = adminDao.findUsername(record.getTargetId());
        String who = username == null ? "user #" + record.getTargetId() : "'" + username + "'";
        if (UndoRecord.SELLER_APPROVED.equals(record.getActionType())) {
            return "Approved the seller application of " + who;
        }
        return "Rejected the seller application of " + who;
    }

    /**
     * Throws an exception if the user is not an admin.
     *
     * @param user the user to check
     * @throws ShopException if the user's role is not ADMIN
     * @throws SQLException  if the role cannot be read from the database
     */
    private void requireAdmin(User user) throws ShopException, SQLException {
        if (user.getRole() != Role.ADMIN
                || !Role.ADMIN.name().equals(adminDao.findRole(user.getUserId()))) {
            throw new ShopException("Only admins can do this.");
        }
    }

    /**
     * Creates an admin service.
     */
    public AdminService() {
    }
}
