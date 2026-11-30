package com.mycompany.oop.core.finals.model;

import java.time.LocalDateTime;

/**
 * Purpose: Represents a payment record associated with a {@link Rental}, tracking amount,
 * payment method, date, and payment status.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields exposed via public getters/setters and a state-mutation
 *   helper {@code markAsPaid()}.
 * - Composition: Holds a {@code LocalDateTime} instance for the payment timestamp.
 */
public class RentalPayment { // Domain model class representing a payment for a rental

    private int paymentId; // [OOP: Encapsulation] Stores the unique payment ID privately
    private int rentalId; // [OOP: Encapsulation] Stores the associated rental ID privately
    private int amountCentavos; // [OOP: Encapsulation] Stores the payment amount in centavos privately
    private String paymentMethod; // [OOP: Encapsulation] Stores the payment method privately (e.g., cash, GCash)
    private LocalDateTime paymentDate; // [OOP: Encapsulation & Composition] Stores the payment timestamp privately
    private String paymentStatus; // [OOP: Encapsulation] Stores the payment status string privately

    public RentalPayment(int paymentId, int rentalId, int amountCentavos, // Constructor initializing all payment fields
                     String paymentMethod, LocalDateTime paymentDate, // Payment method and date parameters
                     String paymentStatus) { // Payment status parameter

    this.paymentId = paymentId; // Assigns the payment ID
    this.rentalId = rentalId; // Assigns the associated rental ID
    this.amountCentavos = amountCentavos; // Assigns the payment amount in centavos
    this.paymentMethod = paymentMethod; // Assigns the payment method
    this.paymentDate = paymentDate; // Assigns the payment date/time
    this.paymentStatus = paymentStatus; // Assigns the payment status
}

    public int getPaymentId() { // [OOP: Encapsulation] Returns the payment ID
        return paymentId; // Returns private paymentId field
    }

    public void setPaymentId(int paymentId) { // [OOP: Encapsulation] Updates the payment ID
        this.paymentId = paymentId; // Assigns the new payment ID
    }

    public int getRentalId() { // [OOP: Encapsulation] Returns the associated rental ID
        return rentalId; // Returns private rentalId field
    }

    public void setRentalId(int rentalId) { // [OOP: Encapsulation] Updates the associated rental ID
        this.rentalId = rentalId; // Assigns the new rental ID
    }

    public int getAmountCentavos() { // [OOP: Encapsulation] Returns the payment amount in centavos
        return amountCentavos; // Returns private amountCentavos field
    }

    public void setAmountCentavos(int amountCentavos) { // [OOP: Encapsulation] Updates the payment amount
        this.amountCentavos = amountCentavos; // Assigns the new amount in centavos
    }

    public String getPaymentMethod() { // [OOP: Encapsulation] Returns the payment method
        return paymentMethod; // Returns private paymentMethod field
    }

    public void setPaymentMethod(String paymentMethod) { // [OOP: Encapsulation] Updates the payment method
        this.paymentMethod = paymentMethod; // Assigns the new payment method
    }

    public LocalDateTime getPaymentDate() { // [OOP: Encapsulation] Returns the payment date/time
        return paymentDate; // Returns private paymentDate field
    }

    public void setPaymentDate(LocalDateTime paymentDate) { // [OOP: Encapsulation] Updates the payment date/time
        this.paymentDate = paymentDate; // Assigns the new payment date/time
    }

    public String getPaymentStatus() { // [OOP: Encapsulation] Returns the payment status
        return paymentStatus; // Returns private paymentStatus field
    }

    public void setPaymentStatus(String paymentStatus) { // [OOP: Encapsulation] Updates the payment status
        this.paymentStatus = paymentStatus; // Assigns the new payment status
    }
    
    public void markAsPaid() { // [OOP: Encapsulation] Marks this payment as completed
    this.paymentStatus = "PAID"; // Sets paymentStatus to "PAID"
}
}
