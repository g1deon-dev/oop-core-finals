package com.mycompany.oop.core.finals.model;

import java.time.LocalDateTime;

/**
 * Purpose: Immutable Data Transfer Object (DTO) representing a summarized sales report entry.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private {@code final} fields exposed only via public getter methods.
 * - Polymorphism (Method Overriding): Overrides {@code Object.toString()} for readable formatting.
 * - Composition: Holds a {@code LocalDateTime} instance for the sale timestamp.
 */
public class SaleReportEntry { // Immutable DTO class representing a single sales report row
    private final long saleId; // [OOP: Encapsulation] Stores the immutable sale ID privately
    private final LocalDateTime saleDate; // [OOP: Encapsulation & Composition] Stores the immutable sale timestamp privately
    private final long totalCentavos; // [OOP: Encapsulation] Stores the immutable sale total in centavos privately

    public SaleReportEntry(long saleId, LocalDateTime saleDate, long totalCentavos) { // Constructor initializing all immutable fields
        this.saleId = saleId; // Assigns the sale ID
        this.saleDate = saleDate; // Assigns the sale timestamp
        this.totalCentavos = totalCentavos; // Assigns the total amount in centavos
    }

    public long getSaleId() { // [OOP: Encapsulation] Returns the sale ID
        return saleId; // Returns private saleId field
    }

    public LocalDateTime getSaleDate() { // [OOP: Encapsulation] Returns the sale timestamp
        return saleDate; // Returns private saleDate field
    }

    public long getTotalCentavos() { // [OOP: Encapsulation] Returns the sale total in centavos
        return totalCentavos; // Returns private totalCentavos field
    }

    @Override // [OOP: Polymorphism - Method Overriding] Overrides Object.toString() for formatted output
    public String toString() { // Returns a string representation of this report entry
        return "SaleReportEntry{" + // Starts string with class name
                "saleId=" + saleId + // Appends saleId
                ", saleDate=" + saleDate + // Appends saleDate
                ", totalCentavos=" + totalCentavos + // Appends totalCentavos
                '}'; // Appends closing brace
    }
}
