package com.shop.model;

/**
 * The role of a user in the system. The value names match the
 * {@code role} column of the {@code users} table.
 *
 * @author Yağmur Çalkan
 * @version 1.0
 */
public enum Role {
    /** A registered user who can shop. Every new user starts with this role. */
    CUSTOMER,
    /** A customer whose seller application was approved; can also sell products. */
    SELLER,
    /** A system administrator who evaluates seller applications. */
    ADMIN
}