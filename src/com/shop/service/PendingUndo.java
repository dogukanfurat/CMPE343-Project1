package com.shop.service;

/**
 * An action that can be undone: what the user is asked to confirm.
 */
public final class PendingUndo {

    /** Id of the entry in the undo log. */
    private final int logId;
    /** Sentence that describes the action. */
    private final String description;

    /** Whether the action is a password change. */
    private final boolean passwordChange;

    /**
     * Creates a description of an undoable action.
     *
     * @param logId       id of the undo log entry
     * @param description    sentence that describes the action
     * @param passwordChange whether the action is a password change
     */
    public PendingUndo(int logId, String description, boolean passwordChange) {
        this.logId = logId;
        this.description = description;
        this.passwordChange = passwordChange;
    }

    /**
     * Tells whether the action is a password change, which needs the password to be undone.
     *
     * @return {@code true} for a password change
     */
    public boolean isPasswordChange() {
        return passwordChange;
    }

    /**
     * Returns the id of the undo log entry.
     *
     * @return the log id
     */
    public int getLogId() {
        return logId;
    }

    /**
     * Returns the sentence that describes the action.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }
}
