package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.Rental;
import com.mycompany.oop.core.finals.model.RentalStatus;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Purpose: Data Access Object (DAO) for creating, querying, and updating Rental records in CSV storage.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private static constants (FILE, HEADERS) conceal the CSV filename and column schema.
 * - Abstraction: Exposes high-level rental persistence and search operations while hiding CSV parsing and serialization.
 * - Polymorphism (Method Overloading): Overloads createRental, updateStatus, and markReturned to accept either
 *   a Connection parameter or omit it.
 */
public class RentalDAO { // [OOP: Abstraction] Provides persistence and query operations for Rental entities

    private static final String FILE = "rentals.csv"; // [OOP: Encapsulation] Private CSV filename constant
    private static final String[] HEADERS = { // [OOP: Encapsulation] Private CSV column headers
        "rental_id", "customer_name", "contact_number", "venue", // Customer and venue columns
        "rental_start", "expected_return", "actual_return", "status", "created_at" // Schedule, status, and audit columns
    };

    public int createRental(Connection conn, Rental rental) throws SQLException { // [OOP: Polymorphism - Method Overloading] Overloaded method accepting Connection
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads existing rental rows from CSV
        int id = CsvStorage.nextIntId(rows, 0); // Generates next sequential rental ID
        rental.setRentalId(id); // Updates the Rental model with its assigned ID
        rows.add(new String[]{ // Appends new rental record row
            String.valueOf(id), // Stores rental_id
            CsvStorage.str(rental.getCustomerName()), // Safely converts customer_name
            CsvStorage.str(rental.getContactNumber()), // Safely converts contact_number
            CsvStorage.str(rental.getVenue()), // Safely converts venue
            CsvStorage.str(rental.getRentalStart()), // Safely converts rental_start timestamp
            CsvStorage.str(rental.getExpectedReturn()), // Safely converts expected_return timestamp
            CsvStorage.str(rental.getActualReturn()), // Safely converts nullable actual_return timestamp
            rental.getStatus().name(), // Stores RentalStatus enum name
            LocalDateTime.now().toString() // Records creation timestamp
        });
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Persists updated rental rows to CSV
        return id; // Returns generated rental ID
    }

    public int createRental(Rental rental) throws SQLException { // [OOP: Polymorphism - Method Overloading] Convenience overload without Connection
        return createRental(null, rental); // Delegates to the two-argument createRental method
    }

    public boolean updateStatus(Connection conn, int rentalId, RentalStatus newStatus) throws SQLException { // [OOP: Polymorphism - Method Overloading] Overloaded method accepting Connection
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all rental rows
        boolean found = false; // Tracks whether target rental was found
        for (String[] r : rows) { // Searches for matching rental_id
            if (Integer.parseInt(r[0]) == rentalId) { // Compares parsed rental_id
                r[7] = newStatus.name(); // Updates status column
                found = true; // Marks as found
                break; // Exits loop early
            }
        }
        if (found) { // Persists changes only if a matching row was updated
            CsvStorage.writeAllRows(FILE, HEADERS, rows); // Writes updated rows back to CSV
        }
        return found; // Returns whether the rental was found and updated
    }

    public boolean updateStatus(int rentalId, RentalStatus newStatus) throws SQLException { // [OOP: Polymorphism - Method Overloading] Convenience overload without Connection
        return updateStatus(null, rentalId, newStatus); // Delegates to three-argument updateStatus
    }

    public boolean markReturned(Connection conn, int rentalId, LocalDateTime actualReturn) throws SQLException { // [OOP: Polymorphism - Method Overloading] Overloaded method accepting Connection
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all rental rows
        boolean found = false; // Tracks whether target rental was found
        for (String[] r : rows) { // Searches for matching rental_id
            if (Integer.parseInt(r[0]) == rentalId) { // Compares parsed rental_id
                r[7] = RentalStatus.RETURNED.name(); // Sets status to RETURNED
                r[6] = actualReturn != null ? actualReturn.toString() : LocalDateTime.now().toString(); // Records actual_return timestamp
                found = true; // Marks as found
                break; // Exits loop early
            }
        }
        if (found) { // Persists changes only if matching rental existed
            CsvStorage.writeAllRows(FILE, HEADERS, rows); // Writes updated rows to CSV
        }
        return found; // Returns whether the rental was marked returned
    }

    public boolean markReturned(int rentalId, LocalDateTime actualReturn) throws SQLException { // [OOP: Polymorphism - Method Overloading] Convenience overload without Connection
        return markReturned(null, rentalId, actualReturn); // Delegates to three-argument markReturned
    }

    public Rental getRentalById(int rentalId) throws SQLException { // [OOP: Abstraction] Looks up a single rental by ID
        for (Rental r : getAllRentals()) { // Iterates through all rentals
            if (r.getRentalId() == rentalId) { // Matches rentalId
                return r; // Returns matching Rental
            }
        }
        return null; // Returns null if not found
    }

    public List<Rental> getAllRentals() throws SQLException { // [OOP: Abstraction] Retrieves all rentals in reverse chronological order
        List<Rental> list = new ArrayList<>(); // Initializes list of Rental models
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Iterates through CSV rows
            Rental rental = new Rental( // Constructs Rental object from core columns
                Integer.parseInt(r[0]), // Parses rental_id
                r[1], // Extracts customer_name
                r[2], // Extracts contact_number
                r[3], // Extracts venue
                CsvStorage.parseNullableDateTime(r[4]), // Parses rental_start
                CsvStorage.parseNullableDateTime(r[5]) // Parses expected_return
            );
            rental.setActualReturn(CsvStorage.parseNullableDateTime(r[6])); // Sets nullable actual_return timestamp
            rental.setStatus(RentalStatus.valueOf(r[7])); // Sets RentalStatus enum
            list.add(rental); // Adds mapped Rental to list
        }
        Collections.reverse(list); // Reverses list so newest rentals appear first
        return list; // Returns all rentals
    }

    public List<Rental> getRentalsByStatus(RentalStatus status) throws SQLException { // [OOP: Abstraction] Filters rentals by RentalStatus
        List<Rental> list = new ArrayList<>(); // Initializes filtered list
        for (Rental r : getAllRentals()) { // Iterates through all rentals
            if (r.getStatus() == status) { // Matches target status
                list.add(r); // Adds matching rental
            }
        }
        return list; // Returns filtered rentals
    }

    public List<Rental> searchRentals(String keyword) throws SQLException { // [OOP: Abstraction] Searches rentals by customer, venue, or contact
        String lower = keyword == null ? "" : keyword.trim().toLowerCase(); // Normalizes search keyword safely
        List<Rental> list = new ArrayList<>(); // Initializes matching rental list
        for (Rental r : getAllRentals()) { // Iterates through all rentals
            if ((r.getCustomerName() != null && r.getCustomerName().toLowerCase().contains(lower)) // Matches customer name
                    || (r.getVenue() != null && r.getVenue().toLowerCase().contains(lower)) // Or matches venue
                    || (r.getContactNumber() != null && r.getContactNumber().toLowerCase().contains(lower))) { // Or matches contact number
                list.add(r); // Adds matching rental
            }
        }
        return list; // Returns matching rentals
    }
}
