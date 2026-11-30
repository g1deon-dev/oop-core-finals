package com.mycompany.oop.core.finals.service;

import com.mycompany.oop.core.finals.dao.RentalPaymentDAO;
import com.mycompany.oop.core.finals.model.RentalPayment;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service layer managing rental payment recording, validation, and settlement.
 *
 * OOP Pillars & Concepts Used:
 *   - Encapsulation: Private final `paymentDAO` field hides persistence details.
 *   - Abstraction: Exposes high-level payment recording and settlement operations
 *     while hiding SQL queries and status-validation rules.
 *   - Composition: Has-a relationship with `RentalPaymentDAO`.
 *   - Polymorphism (Method Overloading): Overloads constructors
 *     (`RentalPaymentService()` and `RentalPaymentService(RentalPaymentDAO)`) and
 *     overloads `markPaymentAsPaid(int)` vs `markPaymentAsPaid(RentalPayment)`.
 */
public class RentalPaymentService {

    private final RentalPaymentDAO paymentDAO; // [OOP: Encapsulation & Composition] Private DAO dependency for payment persistence

    public RentalPaymentService() { // [OOP: Polymorphism - Method Overloading] Default no-arg constructor
        this(new RentalPaymentDAO()); // Delegates to overloaded constructor with default DAO instance
    }

    public RentalPaymentService(RentalPaymentDAO paymentDAO) { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for DAO injection
        this.paymentDAO = paymentDAO; // Assigns injected RentalPaymentDAO
    }

    // ── Database-backed operations ───────────────────────────────────────────

    public List<RentalPayment> getPaymentsByRentalId(int rentalId) throws SQLException { // [OOP: Polymorphism] Returns payments for a rental via List interface
        return paymentDAO.getPaymentsByRentalId(rentalId); // Delegates lookup to RentalPaymentDAO
    }

    public int recordPayment(int rentalId, int amountCentavos, String paymentMethod, boolean paidNow) // [OOP: Abstraction] Validates and records a rental payment
            throws SQLException { // Propagates database errors
        if (rentalId <= 0) { // Validates rental ID is positive
            throw new IllegalArgumentException("Valid rental ID is required."); // Rejects invalid rental ID
        }
        if (amountCentavos <= 0) { // Validates payment amount is positive
            throw new IllegalArgumentException("Payment amount must be greater than zero."); // Rejects non-positive amount
        }
        String method = (paymentMethod == null || paymentMethod.isBlank()) // Checks if payment method was supplied
                ? "CASH" // Defaults blank payment method to CASH
                : paymentMethod.trim().toUpperCase(); // Normalizes payment method to uppercase

        RentalPayment payment = new RentalPayment( // Constructs RentalPayment domain model
                0, // Placeholder payment ID before DB insert
                rentalId, // Links payment to target rental
                amountCentavos, // Sets payment amount in centavos
                method, // Sets normalized payment method
                paidNow ? LocalDateTime.now() : null, // Sets payment timestamp if paid immediately
                paidNow ? "PAID" : "PENDING" // Sets initial status based on paidNow flag
        );
        return paymentDAO.createPayment(payment); // Inserts payment via DAO and returns generated ID
    }

    public void markPaymentAsPaid(int paymentId) throws SQLException { // [OOP: Polymorphism - Method Overloading] Marks a payment as paid by ID and persists
        RentalPayment payment = paymentDAO.getPaymentById(paymentId); // Fetches existing payment record
        if (payment == null) { // Checks if payment exists
            throw new IllegalArgumentException("Payment #" + paymentId + " not found."); // Throws error if missing
        }
        if (!canProcessPayment(payment)) { // Validates payment is eligible to be marked paid
            throw new IllegalStateException("Payment cannot be processed (already paid or invalid)."); // Rejects invalid or already-paid payment
        }
        paymentDAO.markPaymentAsPaid(paymentId); // Updates payment status to PAID in database
    }

    // ── Domain validation helpers ────────────────────────────────────────────

    public boolean isValidPayment(RentalPayment payment) { // Checks basic validity of a RentalPayment object
        if (payment == null) { // Rejects null payment reference
            return false; // Returns false for null input
        }
        return payment.getAmountCentavos() > 0; // Requires strictly positive payment amount
    }

    public void markPaymentAsPaid(RentalPayment payment) { // [OOP: Polymorphism - Method Overloading] Marks an in-memory RentalPayment object as paid
        if (!isValidPayment(payment)) { // Validates payment before mutating state
            throw new IllegalArgumentException("Invalid payment."); // Rejects invalid payment
        }
        payment.markAsPaid(); // Delegates state transition to RentalPayment model
    }

    public boolean isPaymentPaid(RentalPayment payment) { // Checks whether a payment already has PAID status
        if (payment == null) { // Guards against null payment
            return false; // Returns false if null
        }
        return "PAID".equalsIgnoreCase(payment.getPaymentStatus()); // Performs case-insensitive PAID status check
    }

    public boolean canProcessPayment(RentalPayment payment) { // Determines if a payment is valid and not yet paid
        if (!isValidPayment(payment)) { // Ensures payment amount is valid
            return false; // Cannot process invalid payment
        }
        return !isPaymentPaid(payment); // Processable only if not already paid
    }
}
