package com.mycompany.oop.core.finals.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Purpose: Represents a completed or pending sales transaction containing one or more
 * {@link SaleItem} line items, the staff member who processed it, and the total amount.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields with public getters and defensive copying of the {@code items} list
 *   to prevent external mutation of internal state.
 * - Polymorphism (Method Overloading): Overloaded constructors for loading an existing DB sale vs.
 *   creating a new sale prior to persistence.
 * - Composition: Owns a collection of {@code SaleItem} objects and a {@code LocalDateTime} timestamp.
 */
public class Sale { // Domain model class representing a sales transaction

    private long saleId; // [OOP: Encapsulation] Stores the unique sale ID privately
    private int processedBy; // [OOP: Encapsulation] Stores the user ID of the staff who processed the sale
    private long totalCentavos; // [OOP: Encapsulation] Stores the sale total in centavos privately
    private LocalDateTime saleDate; // [OOP: Encapsulation & Composition] Stores the sale timestamp privately
    private List<SaleItem> items; // [OOP: Encapsulation & Composition] Holds the list of line items in this sale

    public Sale(long saleId, int processedBy, // [OOP: Polymorphism - Method Overloading] Full constructor for an existing sale record
                long totalCentavos, LocalDateTime saleDate, // Total amount and sale timestamp parameters
                List<SaleItem> items) { // Line items list parameter
        this.saleId = saleId; // Assigns the sale ID
        this.processedBy = processedBy; // Assigns the processing user ID
        this.totalCentavos = totalCentavos; // Assigns the total amount in centavos
        this.saleDate = saleDate; // Assigns the sale date/time
        this.items = new ArrayList<>(items); // [OOP: Encapsulation] Defensively copies the items list to protect internal state
    }

    // Constructor for a new sale before database insertion
    public Sale(int processedBy, List<SaleItem> items) { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for a new sale
        this(0, processedBy, 0, null, items); // Delegates to the full constructor with default ID, total, and null date
    }

    public long getSaleId() { // [OOP: Encapsulation] Returns the sale ID
        return saleId; // Returns private saleId field
    }

    public int getProcessedBy() { // [OOP: Encapsulation] Returns the ID of the staff who processed the sale
        return processedBy; // Returns private processedBy field
    }

    public long getTotalCentavos() { // [OOP: Encapsulation] Returns the total sale amount in centavos
        return totalCentavos; // Returns private totalCentavos field
    }

    public LocalDateTime getSaleDate() { // [OOP: Encapsulation] Returns the sale timestamp
        return saleDate; // Returns private saleDate field
    }

    public List<SaleItem> getItems() { // [OOP: Encapsulation] Returns a defensive copy of the sale items list
        return new ArrayList<>(items); // Creates a new list copy so callers cannot mutate internal items
    }
}
