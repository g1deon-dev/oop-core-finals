package com.mycompany.oop.core.finals.model;

/**
 * Defines the fixed set of authorization roles a User can hold in the system.
 *
 * OOP Pillars & Concepts Used:
 * - Abstraction (Type-Safe Enumeration): Represents domain role concepts as fixed, strongly-typed enum constants.
 */
public enum UserRole { // [OOP: Abstraction] Declares the UserRole enumeration of valid user roles
    CHAIRPERSON, // Represents the chairperson role with top-level oversight
    BUSINESS_MANAGER, // Represents the business manager role for inventory/approvals
    COMMITTEE_STAFF // Represents the committee staff role with standard operational access
}