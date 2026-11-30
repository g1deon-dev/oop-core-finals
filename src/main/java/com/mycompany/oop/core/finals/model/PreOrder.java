package com.mycompany.oop.core.finals.model;

import java.time.LocalDateTime;

/**
 * Purpose: Represents a customer pre-order managed internally by staff/admin.
 *
 * Fields mirror the Google Sheets columns used by the org:
 *   Order ID | Customer Name | Bundle | Quantity | Total | Status
 * Additional fields (contact_number, notes, created_by, created_at)
 * support internal tracking and audit purposes.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields accessed through public getter methods.
 * - Polymorphism (Method Overloading): Two overloaded constructors for DB retrieval vs. new pre-order creation.
 * - Polymorphism (Method Overriding): Overrides {@code Object.toString()} for readable object representation.
 * - Composition: Holds a {@code PreOrderStatus} enum and {@code LocalDateTime} as member fields.
 */
public class PreOrder { // Domain model class representing a customer pre-order

    private int orderId; // [OOP: Encapsulation] Stores the unique pre-order ID privately
    private String customerName; // [OOP: Encapsulation] Stores the customer's full name privately
    private String contactNumber; // [OOP: Encapsulation] Stores the customer's contact number privately (e.g. "09xxxxxxxxx")
    private Integer bundleId; // [OOP: Encapsulation] Stores the bundle ID privately (null when ordering a standalone product)
    private Integer productId; // [OOP: Encapsulation] Stores the product ID privately (null when ordering a bundle)
    private int quantity; // [OOP: Encapsulation] Stores the ordered quantity privately
    private long totalCentavos; // [OOP: Encapsulation] Stores price x quantity in centavos privately to avoid floating-point errors
    private PreOrderStatus status; // [OOP: Encapsulation & Composition] Holds the current lifecycle status of the pre-order
    private String notes; // [OOP: Encapsulation] Stores optional internal notes privately
    private int createdBy; // [OOP: Encapsulation] Stores the user_id of the staff member who entered the order
    private LocalDateTime createdAt; // [OOP: Encapsulation & Composition] Stores the creation timestamp privately

    // ── Constructor for retrieving an existing record from the DB ────────────
    public PreOrder(int orderId, // [OOP: Polymorphism - Method Overloading] Full constructor for loading an existing DB record
                    String customerName, // Customer name parameter
                    String contactNumber, // Contact number parameter
                    Integer bundleId, // Optional bundle ID parameter
                    Integer productId, // Optional product ID parameter
                    int quantity, // Ordered quantity parameter
                    long totalCentavos, // Total amount in centavos parameter
                    PreOrderStatus status, // Pre-order status parameter
                    String notes, // Optional notes parameter
                    int createdBy, // Staff user ID parameter
                    LocalDateTime createdAt) { // Creation timestamp parameter
        this.orderId = orderId; // Assigns the pre-order ID
        this.customerName = customerName; // Assigns the customer name
        this.contactNumber = contactNumber; // Assigns the contact number
        this.bundleId = bundleId; // Assigns the bundle ID
        this.productId = productId; // Assigns the product ID
        this.quantity = quantity; // Assigns the ordered quantity
        this.totalCentavos = totalCentavos; // Assigns the total amount in centavos
        this.status = status; // Assigns the pre-order status
        this.notes = notes; // Assigns the internal notes
        this.createdBy = createdBy; // Assigns the creator's user ID
        this.createdAt = createdAt; // Assigns the creation timestamp
    }

    // ── Constructor for creating a new pre-order (ID and timestamp from DB) ──
    public PreOrder(String customerName, // [OOP: Polymorphism - Method Overloading] Overloaded constructor for creating a new pre-order
                    String contactNumber, // Contact number parameter
                    Integer bundleId, // Optional bundle ID parameter
                    Integer productId, // Optional product ID parameter
                    int quantity, // Ordered quantity parameter
                    long totalCentavos, // Total amount in centavos parameter
                    String notes, // Optional notes parameter
                    int createdBy) { // Staff user ID parameter
        this(0, customerName, contactNumber, bundleId, productId, // Delegates to the full constructor with default ID 0
             quantity, totalCentavos, PreOrderStatus.PENDING, notes, // Defaults status to PENDING
             createdBy, null); // Leaves createdAt null until persisted by the DB
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public int getOrderId()           { return orderId; } // [OOP: Encapsulation] Returns the pre-order ID
    public String getCustomerName()   { return customerName; } // [OOP: Encapsulation] Returns the customer name
    public String getContactNumber()  { return contactNumber; } // [OOP: Encapsulation] Returns the contact number
    public Integer getBundleId()      { return bundleId; } // [OOP: Encapsulation] Returns the bundle ID
    public Integer getProductId()     { return productId; } // [OOP: Encapsulation] Returns the product ID
    public int getQuantity()          { return quantity; } // [OOP: Encapsulation] Returns the ordered quantity
    public long getTotalCentavos()    { return totalCentavos; } // [OOP: Encapsulation] Returns the total in centavos
    public PreOrderStatus getStatus() { return status; } // [OOP: Encapsulation] Returns the pre-order status
    public String getNotes()          { return notes; } // [OOP: Encapsulation] Returns the internal notes
    public int getCreatedBy()         { return createdBy; } // [OOP: Encapsulation] Returns the creator's user ID
    public LocalDateTime getCreatedAt() { return createdAt; } // [OOP: Encapsulation] Returns the creation timestamp

    // ── Convenience helper ───────────────────────────────────────────────────

    /** Returns the total formatted as "₱X.XX" for display. */
    public String getFormattedTotal() { // Formats the centavo total into Philippine Peso currency text
        return String.format("₱%,.2f", totalCentavos / 100.0); // Converts centavos to pesos and formats with two decimals
    }

    @Override // [OOP: Polymorphism - Method Overriding] Overrides Object.toString() for readable logging/debugging
    public String toString() { // Returns a concise string summary of this pre-order
        return "PreOrder{orderId=" + orderId // Starts the formatted string with orderId
            + ", customer='" + customerName + "'" // Appends the customer name
            + ", qty=" + quantity // Appends the quantity
            + ", total=" + getFormattedTotal() // Appends the formatted total
            + ", status=" + status + "}"; // Appends the status and closing brace
    }
}
