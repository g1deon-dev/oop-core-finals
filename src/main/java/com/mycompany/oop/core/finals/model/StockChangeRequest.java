package com.mycompany.oop.core.finals.model;

import java.time.LocalDateTime;

/**
 * Represents a request to adjust product stock, including requester, reviewer, status, and timestamps.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields accessed only through public getter methods.
 * - Polymorphism (Method Overloading): Two overloaded constructors for existing DB records vs. new pending requests.
 * - Composition / Aggregation: Has-a relationship with StockChangeStatus to track the request's workflow state.
 */
public class StockChangeRequest { // Declares the StockChangeRequest model class

    private int requestId; // [OOP: Encapsulation] Stores the unique request ID privately
    private int productId; // [OOP: Encapsulation] Stores the target product ID privately
    private int requestedQuantity; // [OOP: Encapsulation] Stores the requested quantity change privately
    private String reason; // [OOP: Encapsulation] Stores the justification for the request privately
    private StockChangeStatus status; // [OOP: Encapsulation, Composition] Stores the current StockChangeStatus enum privately
    private int requestedBy; // [OOP: Encapsulation] Stores the ID of the user who submitted the request privately
    private Integer reviewedBy; // [OOP: Encapsulation] Stores the nullable ID of the reviewing user privately
    private String reviewNotes; // [OOP: Encapsulation] Stores optional reviewer notes privately
    private LocalDateTime createdAt; // [OOP: Encapsulation] Stores the request creation timestamp privately
    private LocalDateTime reviewedAt; // [OOP: Encapsulation] Stores the nullable review timestamp privately

    public StockChangeRequest(int requestId, int productId, int requestedQuantity, // [OOP: Polymorphism - Method Overloading] 10-argument constructor for existing DB records
                              String reason, StockChangeStatus status, // Accepts reason and current workflow status
                              int requestedBy, Integer reviewedBy, String reviewNotes, // Accepts requester, reviewer, and review notes
                              LocalDateTime createdAt, LocalDateTime reviewedAt) { // Accepts creation and review timestamps
        this.requestId = requestId; // Assigns the request ID parameter to the instance field
        this.productId = productId; // Assigns the product ID parameter to the instance field
        this.requestedQuantity = requestedQuantity; // Assigns the requested quantity parameter to the instance field
        this.reason = reason; // Assigns the reason parameter to the instance field
        this.status = status; // Assigns the StockChangeStatus parameter to the instance field
        this.requestedBy = requestedBy; // Assigns the requester user ID parameter to the instance field
        this.reviewedBy = reviewedBy; // Assigns the reviewer user ID parameter to the instance field
        this.reviewNotes = reviewNotes; // Assigns the review notes parameter to the instance field
        this.createdAt = createdAt; // Assigns the creation timestamp parameter to the instance field
        this.reviewedAt = reviewedAt; // Assigns the review timestamp parameter to the instance field
    }

    // Constructor for a new request before DB insertion
    public StockChangeRequest(int productId, int requestedQuantity, String reason, int requestedBy) { // [OOP: Polymorphism - Method Overloading] 4-argument constructor for new requests
        this(0, productId, requestedQuantity, reason, StockChangeStatus.PENDING, // Delegates to the 10-argument constructor with default ID and PENDING status
             requestedBy, null, null, null, null); // Initializes review fields and timestamps to null
    }

    public int getRequestId() { // [OOP: Encapsulation] Public getter exposing the request ID
        return requestId; // Returns the private requestId field
    }

    public int getProductId() { // [OOP: Encapsulation] Public getter exposing the product ID
        return productId; // Returns the private productId field
    }

    public int getRequestedQuantity() { // [OOP: Encapsulation] Public getter exposing the requested quantity
        return requestedQuantity; // Returns the private requestedQuantity field
    }

    public String getReason() { // [OOP: Encapsulation] Public getter exposing the request reason
        return reason; // Returns the private reason field
    }

    public StockChangeStatus getStatus() { // [OOP: Encapsulation] Public getter exposing the request status
        return status; // Returns the private StockChangeStatus field
    }

    public int getRequestedBy() { // [OOP: Encapsulation] Public getter exposing the requester user ID
        return requestedBy; // Returns the private requestedBy field
    }

    public Integer getReviewedBy() { // [OOP: Encapsulation] Public getter exposing the reviewer user ID
        return reviewedBy; // Returns the private reviewedBy field
    }

    public String getReviewNotes() { // [OOP: Encapsulation] Public getter exposing the review notes
        return reviewNotes; // Returns the private reviewNotes field
    }

    public LocalDateTime getCreatedAt() { // [OOP: Encapsulation] Public getter exposing the creation timestamp
        return createdAt; // Returns the private createdAt field
    }

    public LocalDateTime getReviewedAt() { // [OOP: Encapsulation] Public getter exposing the review timestamp
        return reviewedAt; // Returns the private reviewedAt field
    }
}
