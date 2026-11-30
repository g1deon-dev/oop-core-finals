package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.RentalItem;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Purpose: Data Access Object (DAO) for creating, querying, and deleting RentalItem records in CSV storage.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private static constants (FILE, HEADERS) conceal the CSV filename and column schema.
 * - Abstraction: Exposes high-level rental item persistence operations while hiding CSV file I/O and row parsing.
 * - Polymorphism (Method Overloading): Overloads addRentalItem to accept either (Connection, RentalItem) or (RentalItem).
 */
public class RentalItemDAO { // [OOP: Abstraction] Provides persistence API for RentalItem entities

    private static final String FILE = "rental_items.csv"; // [OOP: Encapsulation] Private CSV filename constant
    private static final String[] HEADERS = { // [OOP: Encapsulation] Private CSV column headers
        "rental_item_id", "rental_id", "product_id", "product_name", "quantity", "rental_price_centavos" // Rental item columns
    };

    public int addRentalItem(Connection conn, RentalItem item) throws SQLException { // [OOP: Polymorphism - Method Overloading] Overloaded method accepting Connection
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads existing rental item rows from CSV
        int id = CsvStorage.nextIntId(rows, 0); // Generates next sequential rental_item_id
        item.setRentalItemId(id); // Updates RentalItem model with generated ID
        rows.add(new String[]{ // Appends new rental item row
            String.valueOf(id), // Stores rental_item_id
            String.valueOf(item.getRentalId()), // Stores parent rental_id
            item.getProductId() > 0 ? String.valueOf(item.getProductId()) : "", // Stores product_id if positive, else empty
            CsvStorage.str(item.getProductName()), // Safely converts product_name
            String.valueOf(item.getQuantity()), // Stores rented quantity
            String.valueOf(item.getRentalPriceCentavos()) // Stores rental price in centavos
        });
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Persists updated rental items to CSV
        return id; // Returns generated rental_item_id
    }

    public int addRentalItem(RentalItem item) throws SQLException { // [OOP: Polymorphism - Method Overloading] Convenience overload without Connection
        return addRentalItem(null, item); // Delegates to two-argument addRentalItem
    }

    public List<RentalItem> getItemsByRentalId(int rentalId) throws SQLException { // [OOP: Abstraction] Retrieves all items belonging to a rental
        List<RentalItem> items = new ArrayList<>(); // Initializes list of matching RentalItem objects
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Scans all rental item rows
            if (Integer.parseInt(r[1]) == rentalId) { // Matches parent rental_id
                int productId = r[2].isEmpty() ? 0 : Integer.parseInt(r[2]); // Parses optional product_id
                items.add(new RentalItem( // Constructs and adds RentalItem model
                    Integer.parseInt(r[0]), // Parses rental_item_id
                    rentalId, // Sets parent rental_id
                    productId, // Sets product_id
                    r[3], // Extracts product_name
                    Integer.parseInt(r[4]), // Parses quantity
                    Integer.parseInt(r[5]) // Parses rental_price_centavos
                ));
            }
        }
        return items; // Returns matching rental items
    }

    public boolean deleteItemsByRentalId(Connection conn, int rentalId) throws SQLException { // [OOP: Abstraction] Deletes all items associated with a rental
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all rental item rows
        boolean removed = rows.removeIf(r -> Integer.parseInt(r[1]) == rentalId); // Removes rows matching rental_id
        if (removed) { // Persists changes only if at least one row was removed
            CsvStorage.writeAllRows(FILE, HEADERS, rows); // Writes remaining rows back to CSV
        }
        return removed; // Returns whether any items were deleted
    }
}
