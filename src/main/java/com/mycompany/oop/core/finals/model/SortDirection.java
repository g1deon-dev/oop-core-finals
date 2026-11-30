package com.mycompany.oop.core.finals.model;

/**
 * Defines the ordering directions used when sorting collections or query results.
 *
 * OOP Pillars & Concepts Used:
 * - Abstraction (Type-Safe Enumeration): Abstracts sort order choices into strongly-typed enum constants.
 */
public enum SortDirection { // [OOP: Abstraction] Declares the SortDirection enumeration
    ASCENDING, // Sort values from lowest to highest (A-Z, 0-9)
    DESCENDING // Sort values from highest to lowest (Z-A, 9-0)
}
