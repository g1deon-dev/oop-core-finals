package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.RentalPayment;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Purpose: Data Access Object (DAO) for creating, updating, and querying RentalPayment records in CSV storage.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private static constants (FILE, HEADERS) and private helper method (mapRow) hide internal CSV
 *   storage details and row-to-object mapping.
 * - Abstraction: Exposes payment persistence and lookup methods while abstracting CSV file I/O.
 * - Polymorphism (Method Overloading): Overloads createPayment to accept either (Connection, RentalPayment) or (RentalPayment).
 */
public class RentalPaymentDAO { // [OOP: Abstraction] Provides persistence API for RentalPayment entities

    private static final String FILE = "rental_payments.csv"; // [OOP: Encapsulation] Private CSV filename constant
    private static final String[] HEADERS = { // [OOP: Encapsulation] Private CSV column headers
        "payment_id", "rental_id", "amount_centavos", "payment_method", "payment_date", "payment_status" // Payment columns
    };

    public int createPayment(Connection conn, RentalPayment payment) throws SQLException { // [OOP: Polymorphism - Method Overloading] Overloaded method accepting Connection
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads existing payment rows from CSV
        int id = CsvStorage.nextIntId(rows, 0); // Generates next sequential payment ID
        payment.setPaymentId(id); // Updates RentalPayment model with generated ID
        rows.add(new String[]{ // Appends new payment row
            String.valueOf(id), // Stores payment_id
            String.valueOf(payment.getRentalId()), // Stores associated rental_id
            String.valueOf(payment.getAmountCentavos()), // Stores payment amount in centavos
            CsvStorage.str(payment.getPaymentMethod()), // Safely converts payment_method
            CsvStorage.str(payment.getPaymentDate()), // Safely converts nullable payment_date
            CsvStorage.str(payment.getPaymentStatus()) // Safely converts payment_status
        });
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Persists updated payment rows to CSV
        return id; // Returns generated payment ID
    }

    public int createPayment(RentalPayment payment) throws SQLException { // [OOP: Polymorphism - Method Overloading] Convenience overload without Connection
        return createPayment(null, payment); // Delegates to two-argument createPayment
    }

    public boolean markPaymentAsPaid(int paymentId) throws SQLException { // [OOP: Abstraction] Marks a payment as PAID with current timestamp
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all payment rows
        boolean found = false; // Tracks whether payment ID was found
        for (String[] r : rows) { // Searches for matching payment_id
            if (Integer.parseInt(r[0]) == paymentId) { // Compares parsed payment_id
                r[5] = "PAID"; // Updates payment_status to PAID
                r[4] = LocalDateTime.now().toString(); // Records payment_date timestamp
                found = true; // Marks as found
                break; // Exits loop early
            }
        }
        if (found) { // Persists changes only if payment existed
            CsvStorage.writeAllRows(FILE, HEADERS, rows); // Writes updated rows back to CSV
        }
        return found; // Returns whether the payment was updated
    }

    public List<RentalPayment> getPaymentsByRentalId(int rentalId) throws SQLException { // [OOP: Abstraction] Retrieves all payments for a given rental
        List<RentalPayment> list = new ArrayList<>(); // Initializes list of matching payments
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Scans all payment rows
            if (Integer.parseInt(r[1]) == rentalId) { // Matches rental_id column
                list.add(mapRow(r)); // Maps row to RentalPayment and adds to list
            }
        }
        Collections.reverse(list); // Reverses list so newest payments appear first
        return list; // Returns payments for the rental
    }

    public RentalPayment getPaymentById(int paymentId) throws SQLException { // [OOP: Abstraction] Looks up a single payment by ID
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Scans all payment rows
            if (Integer.parseInt(r[0]) == paymentId) { // Matches payment_id column
                return mapRow(r); // Maps and returns matching RentalPayment
            }
        }
        return null; // Returns null if not found
    }

    private RentalPayment mapRow(String[] r) { // [OOP: Encapsulation] Private helper mapping a CSV row to a RentalPayment model
        return new RentalPayment( // Constructs RentalPayment instance
            Integer.parseInt(r[0]), // Parses payment_id
            Integer.parseInt(r[1]), // Parses rental_id
            Integer.parseInt(r[2]), // Parses amount_centavos
            r[3], // Extracts payment_method
            CsvStorage.parseNullableDateTime(r[4]), // Parses nullable payment_date
            r[5] // Extracts payment_status
        );
    }
}
