package com.mycompany.oop.core.finals.model;

/**
 * Purpose: Defines the lifecycle statuses for a customer pre-order.
 *
 * PENDING   – order placed, awaiting admin action
 * READY     – admin has set the order aside / items prepared
 * FULFILLED – order handed over to customer; stock deducted
 * CANCELLED – order cancelled by staff or admin
 *
 * OOP Pillars & Concepts Used:
 * - Abstraction: Models a fixed set of domain states as a type-safe enumeration,
 *   abstracting raw status codes away from callers.
 * - Inheritance: Implicitly extends {@code java.lang.Enum}.
 */
public enum PreOrderStatus { // [OOP: Abstraction] Enumeration representing valid pre-order lifecycle states
    PENDING, // Order placed, awaiting admin action
    READY, // Admin has prepared/set aside the order items
    FULFILLED, // Order handed over to customer and stock deducted
    CANCELLED // Order cancelled by staff or admin
}
