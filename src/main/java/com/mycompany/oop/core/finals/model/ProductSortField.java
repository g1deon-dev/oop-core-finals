package com.mycompany.oop.core.finals.model;

/**
 * Defines the product attributes available for sorting product queries or tables.
 *
 * OOP Pillars & Concepts Used:
 * - Abstraction (Type-Safe Enumeration): Abstracts valid sort-by fields into strongly-typed constants.
 */
public enum ProductSortField { // [OOP: Abstraction] Declares the ProductSortField enumeration
    ID, // Sort by product ID
    NAME, // Sort by product name
    QUANTITY, // Sort by stock quantity
    PRICE // Sort by unit price
}
