package com.mycompany.oop.core.finals.model;

import java.time.LocalDateTime;

/**
 * Represents an audit log entry recording a stock quantity change for a product.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields accessed only through public getter methods.
 * - Polymorphism (Method Overloading): Two overloaded constructors supporting both persisted records and new movements before DB insertion.
 */
public class StockMovement { // Declares the StockMovement model class

    private int movementId; // [OOP: Encapsulation] Stores the unique movement ID privately
    private int productId; // [OOP: Encapsulation] Stores the associated product ID privately
    private int changeAmount; // [OOP: Encapsulation] Stores the signed stock quantity delta privately
    private String reason; // [OOP: Encapsulation] Stores the reason/description for the stock movement privately
    private Long referenceId; // [OOP: Encapsulation] Stores an optional reference ID (e.g., request or sale ID) privately
    private int createdBy; // [OOP: Encapsulation] Stores the ID of the user who created the movement privately
    private LocalDateTime createdAt; // [OOP: Encapsulation] Stores the timestamp when the movement was recorded privately

    public StockMovement(int movementId, int productId, int changeAmount, // [OOP: Polymorphism - Method Overloading] 7-argument constructor for existing DB records
                         String reason, Long referenceId, int createdBy, // Accepts movement reason, optional reference, and creator ID
                         LocalDateTime createdAt) { // Accepts creation timestamp
        this.movementId = movementId; // Assigns the movement ID parameter to the instance field
        this.productId = productId; // Assigns the product ID parameter to the instance field
        this.changeAmount = changeAmount; // Assigns the change amount parameter to the instance field
        this.reason = reason; // Assigns the reason parameter to the instance field
        this.referenceId = referenceId; // Assigns the reference ID parameter to the instance field
        this.createdBy = createdBy; // Assigns the creator user ID parameter to the instance field
        this.createdAt = createdAt; // Assigns the creation timestamp parameter to the instance field
    }

    // Constructor for creating a new movement before DB insertion
    public StockMovement(int productId, int changeAmount, String reason, // [OOP: Polymorphism - Method Overloading] 5-argument constructor for new movements
                         Long referenceId, int createdBy) { // Accepts optional reference ID and creator user ID
        this(0, productId, changeAmount, reason, referenceId, createdBy, null); // Delegates to the 7-argument constructor with default ID and null timestamp
    }

    public int getMovementId() { // [OOP: Encapsulation] Public getter exposing the movement ID
        return movementId; // Returns the private movementId field
    }

    public int getProductId() { // [OOP: Encapsulation] Public getter exposing the product ID
        return productId; // Returns the private productId field
    }

    public int getChangeAmount() { // [OOP: Encapsulation] Public getter exposing the stock change amount
        return changeAmount; // Returns the private changeAmount field
    }

    public String getReason() { // [OOP: Encapsulation] Public getter exposing the movement reason
        return reason; // Returns the private reason field
    }

    public Long getReferenceId() { // [OOP: Encapsulation] Public getter exposing the optional reference ID
        return referenceId; // Returns the private referenceId field
    }

    public int getCreatedBy() { // [OOP: Encapsulation] Public getter exposing the creator user ID
        return createdBy; // Returns the private createdBy field
    }

    public LocalDateTime getCreatedAt() { // [OOP: Encapsulation] Public getter exposing the creation timestamp
        return createdAt; // Returns the private createdAt field
    }
}
