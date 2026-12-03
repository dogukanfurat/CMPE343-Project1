package com.shop.model;

/**
 * One entry of the undo log: a change that can be taken back. The entry remembers the
 * value before the change and the value after it, so the change can be reverted later.
 * It only holds values; the database access creates it.
 */
public class UndoRecord {

    /** Action type for a changed first name. */
    public static final String NAME_CHANGE = "NAME_CHANGE";

    /** Action type for a changed last name. */
    public static final String SURNAME_CHANGE = "SURNAME_CHANGE";

    /** Action type for a changed password. */
    public static final String PASSWORD_CHANGE = "PASSWORD_CHANGE";

    /** Action type for an approved seller application. */
    public static final String SELLER_APPROVED = "SELLER_APPROVED";

    /** Action type for a rejected seller application. */
    public static final String SELLER_REJECTED = "SELLER_REJECTED";

    /** Id of the log entry. */
    private final int logId;

    /** What kind of change it was, one of the action type constants. */
    private final String actionType;

    /** Id of the user the change was applied to. */
    private final int targetId;

    /** The value before the change. */
    private final String oldValue;

    /** The value after the change. */
    private final String newValue;

    /**
     * Creates an undo record.
     *
     * @param logId      id of the log entry
     * @param actionType kind of change
     * @param targetId   id of the user the change was applied to
     * @param oldValue   value before the change
     * @param newValue   value after the change
     */
    public UndoRecord(int logId, String actionType, int targetId, String oldValue, String newValue) {
        this.logId = logId;
        this.actionType = actionType;
        this.targetId = targetId;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    /**
     * Returns the id of the log entry.
     *
     * @return the log id
     */
    public int getLogId() {
        return logId;
    }

    /**
     * Returns the kind of change.
     *
     * @return one of the action type constants
     */
    public String getActionType() {
        return actionType;
    }

    /**
     * Returns the id of the user the change was applied to.
     *
     * @return the target user's id
     */
    public int getTargetId() {
        return targetId;
    }

    /**
     * Returns the value before the change.
     *
     * @return the old value
     */
    public String getOldValue() {
        return oldValue;
    }

    /**
     * Returns the value after the change.
     *
     * @return the new value
     */
    public String getNewValue() {
        return newValue;
    }
}
