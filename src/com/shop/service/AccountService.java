package com.shop.service;

import com.shop.dao.AccountDao;
import com.shop.model.UndoRecord;
import com.shop.model.User;
import com.shop.util.PasswordUtil;
import com.shop.util.Validator;
import java.sql.SQLException;

/**
 * Business rules for the account settings: changing the name, the last name and the password,
 * and taking the latest change back. Every change is written to the undo log.
 * After a successful change the logged-in {@link User} object is updated too, so the
 * menus show the new value at once.
 */
public class AccountService {

    /** Access to the users and the undo log. */
    private final AccountDao accountDao = new AccountDao();

    /**
     * Changes the first name of the user.
     *
     * @param user    the logged-in user
     * @param newName the new first name
     * @throws ShopException if the name is not valid or is the same as now
     * @throws SQLException  if the change cannot be saved
     */
    public void changeName(User user, String newName) throws ShopException, SQLException {
        String name = newName.trim();
        if (!Validator.isValidName(name)) {
            throw new ShopException("The name may only contain letters, spaces, apostrophes "
                    + "and hyphens.");
        }
        if (name.equals(user.getName())) {
            throw new ShopException("This is already your name.");
        }
        saveChange(user, UndoRecord.NAME_CHANGE, user.getName(), name);
        user.setName(name);
    }

    /**
     * Changes the last name of the user.
     *
     * @param user       the logged-in user
     * @param newSurname the new last name
     * @throws ShopException if the name is not valid or is the same as now
     * @throws SQLException  if the change cannot be saved
     */
    public void changeSurname(User user, String newSurname) throws ShopException, SQLException {
        String surname = newSurname.trim();
        if (!Validator.isValidName(surname)) {
            throw new ShopException("The last name may only contain letters, spaces, "
                    + "apostrophes and hyphens.");
        }
        if (surname.equals(user.getSurname())) {
            throw new ShopException("This is already your last name.");
        }
        saveChange(user, UndoRecord.SURNAME_CHANGE, user.getSurname(), surname);
        user.setSurname(surname);
    }

    /**
     * Changes the password of the user. The current password must be given first.
     *
     * @param user            the logged-in user
     * @param currentPassword the password the user has now
     * @param newPassword     the new password
     * @throws ShopException if the current password is wrong, or the new one is not valid
     *                       or the same as the current one
     * @throws SQLException  if the change cannot be saved
     */
    public void changePassword(User user, String currentPassword, String newPassword)
            throws ShopException, SQLException {
        if (!PasswordUtil.verify(currentPassword, user.getPasswordHash())) {
            throw new ShopException("The current password is wrong.");
        }
        if (!Validator.isValidPassword(newPassword)) {
            throw new ShopException(Validator.passwordRule());
        }
        if (newPassword.equals(currentPassword)) {
            throw new ShopException("The new password must be different from the current one.");
        }
        String newHash = PasswordUtil.hash(newPassword);
        saveChange(user, UndoRecord.PASSWORD_CHANGE, user.getPasswordHash(), newHash);
        user.setPasswordHash(newHash);
    }

    /**
     * Describes the account change that an undo would take back now.
     *
     * @param user the logged-in user
     * @return the change with its sentence, or {@code null} if there is nothing to undo
     * @throws SQLException if the database cannot be read
     */
    public PendingUndo findLastChange(User user) throws SQLException {
        UndoRecord record = accountDao.findLastUndoable(user.getUserId());
        if (record == null) {
            return null;
        }
        return new PendingUndo(record.getLogId(), describe(record),
                UndoRecord.PASSWORD_CHANGE.equals(record.getActionType()));
    }

    /**
     * Takes the latest account change back and updates the logged-in user.
     *
     * @param user the logged-in user
     * @param logId the change the user confirmed, from {@link #findLastChange}
     * @param currentPassword the password typed to confirm; only needed to undo a password change
     * @return a short sentence that tells what was undone
     * @throws ShopException if there is nothing to undo or the change cannot be undone
     * @throws SQLException  if the undo cannot be saved
     */
    public String undoLastChange(User user, int logId, String currentPassword) throws ShopException, SQLException {
        UndoRecord record = accountDao.findLastUndoable(user.getUserId());
        if (record == null || record.getLogId() != logId) {
            throw new ShopException("Your list of changes changed in the meantime. Nothing was undone.");
        }
        if (UndoRecord.PASSWORD_CHANGE.equals(record.getActionType())
                && (currentPassword == null
                || !PasswordUtil.verify(currentPassword, user.getPasswordHash()))) {
            throw new ShopException("Wrong password. The password change was not undone.");
        }
        String text = describe(record);
        if (!accountDao.undo(user.getUserId(), record)) {
            throw new ShopException("The change cannot be undone: the value has been "
                    + "changed in the meantime.");
        }
        if (UndoRecord.NAME_CHANGE.equals(record.getActionType())) {
            user.setName(record.getOldValue());
        } else if (UndoRecord.SURNAME_CHANGE.equals(record.getActionType())) {
            user.setSurname(record.getOldValue());
        } else {
            user.setPasswordHash(record.getOldValue());
        }
        return text;
    }

    /**
     * Saves a change and its log entry.
     *
     * @param user       the logged-in user
     * @param actionType the kind of change
     * @param oldValue   the value before
     * @param newValue   the value after
     * @throws ShopException if the stored value is not the expected one
     * @throws SQLException  if the change cannot be saved
     */
    private void saveChange(User user, String actionType, String oldValue, String newValue)
            throws ShopException, SQLException {
        if (!accountDao.changeValue(user.getUserId(), actionType, oldValue, newValue)) {
            throw new ShopException("Your account was changed somewhere else. "
                    + "Please log in again.");
        }
    }

    /**
     * Writes a short English sentence about a change. A password is never shown.
     *
     * @param record the change
     * @return the sentence
     */
    private String describe(UndoRecord record) {
        if (UndoRecord.NAME_CHANGE.equals(record.getActionType())) {
            return "Changed your name from '" + record.getOldValue() + "' to '"
                    + record.getNewValue() + "'";
        }
        if (UndoRecord.SURNAME_CHANGE.equals(record.getActionType())) {
            return "Changed your last name from '" + record.getOldValue() + "' to '"
                    + record.getNewValue() + "'";
        }
        return "Changed your password";
    }

    /**
     * Creates an account service.
     */
    public AccountService() {
    }
}
