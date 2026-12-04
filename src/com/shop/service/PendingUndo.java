package com.shop.service;

/**
 * An action that can be undone: what the user is asked to confirm.
 */
public final class PendingUndo {

    /** Id of the entry in the undo log. */
    private final int logId;
    /** Sentence that describes the action. */
    private final String description;

    /**
     * Creates a description of an undoable action.
     *
     * @param logId       id of the undo log entry
     * @param description sentence that describes the action
     */
    public PendingUndo(int logId, String description) {
        this.logId = logId;
        this.description = description;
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
