package com.mycompany.oop.core.finals.model;

/**
 * Defines the inventory availability states for a product based on its quantity and threshold.
 *
 * OOP Pillars & Concepts Used:
 * - Abstraction (Type-Safe Enumeration): Abstracts stock level classifications into strongly-typed constants.
 */
public enum StockStatus { // [OOP: Abstraction] Declares the StockStatus enumeration
    IN_STOCK, // Product quantity is above the low-stock threshold
    LOW_STOCK, // Product quantity is at or below the low-stock threshold but greater than zero
    OUT_OF_STOCK // Product quantity is zero
}
