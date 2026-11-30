package com.mycompany.oop.core.finals.model;

/**
 * Defines the lifecycle workflow states of a StockChangeRequest.
 *
 * OOP Pillars & Concepts Used:
 * - Abstraction (Type-Safe Enumeration): Abstracts request approval states into strongly-typed constants.
 */
public enum StockChangeStatus { // [OOP: Abstraction] Declares the StockChangeStatus enumeration
    PENDING, // Request submitted and awaiting review
    APPROVED, // Request approved by a reviewer
    REJECTED, // Request denied by a reviewer
    RECEIVED, // Approved stock change has been physically received/applied
    CANCELLED // Request cancelled before completion
}
