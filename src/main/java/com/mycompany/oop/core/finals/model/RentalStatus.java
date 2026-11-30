package com.mycompany.oop.core.finals.model;

/**
 * Purpose: Defines the lifecycle statuses for a rental transaction.
 *
 * OOP Pillars & Concepts Used:
 * - Abstraction: Models valid rental states as a type-safe enumeration,
 *   abstracting raw status values from callers.
 * - Inheritance: Implicitly extends {@code java.lang.Enum}.
 */
public enum RentalStatus { // [OOP: Abstraction] Enumeration of possible rental lifecycle states

    RESERVED, // Rental is booked/reserved and awaiting pickup or start
    ONGOING, // Rental items are currently out with the customer
    RETURNED, // Rental items have been returned
    CANCELLED // Rental was cancelled

}
