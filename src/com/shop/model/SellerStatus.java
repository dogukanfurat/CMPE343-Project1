package com.shop.model;

/**
 * The state of a user's application to become a seller. The value names match
 * the {@code seller_status} column of the {@code users} table.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public enum SellerStatus {
    /** The user has never applied. */
    NONE,
    /** The user has applied and is waiting for the admin's decision. */
    PENDING,
    /** The admin approved the application; the user is a seller. */
    APPROVED,
    /** The admin rejected the application; the user may apply again. */
    REJECTED
}