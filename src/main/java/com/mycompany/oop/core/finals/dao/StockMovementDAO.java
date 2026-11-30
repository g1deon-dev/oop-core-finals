package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.StockMovement;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Purpose: Data Access Object (DAO) for recording and querying stock movement audit logs in CSV storage.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private static constants (FILE, HEADERS) protect internal CSV filename and schema.
 * - Abstraction: Exposes stock audit persistence operations while hiding CSV serialization and timestamp handling.
 * - Polymorphism (Method Overloading): Provides two overloaded recordMovement(...) methods accepting either
 *   (Connection, StockMovement) or (StockMovement).
 */
public class StockMovementDAO { // [OOP: Abstraction] Provides persistence API for StockMovement audit records

    private static final String FILE = "stock_movements.csv"; // [OOP: Encapsulation] Private CSV filename constant
    private static final String[] HEADERS = { // [OOP: Encapsulation] Private CSV header columns
        "movement_id", "product_id", "change_amount", "reason", "reference_id", "created_by", "created_at" // Audit log columns
    };

    public void recordMovement(Connection conn, StockMovement movement) throws SQLException { // [OOP: Polymorphism - Method Overloading] Overloaded method accepting Connection
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads existing movement rows from CSV
        int id = CsvStorage.nextIntId(rows, 0); // Generates the next sequential movement ID
        LocalDateTime ts = movement.getCreatedAt() != null ? movement.getCreatedAt() : LocalDateTime.now(); // Uses provided timestamp or current time
        rows.add(new String[]{ // Appends new stock movement row
            String.valueOf(id), // Stores generated movement_id
            String.valueOf(movement.getProductId()), // Stores product_id
            String.valueOf(movement.getChangeAmount()), // Stores stock delta
            CsvStorage.str(movement.getReason()), // Safely converts reason string
            CsvStorage.str(movement.getReferenceId()), // Safely converts nullable reference_id
            String.valueOf(movement.getCreatedBy()), // Stores user ID who triggered the movement
            ts.toString() // Formats timestamp as ISO-8601 string
        });
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Persists updated movement rows to CSV
    }

    public void recordMovement(StockMovement movement) throws SQLException { // [OOP: Polymorphism - Method Overloading] Convenience overload without Connection
        recordMovement(null, movement); // Delegates to the two-argument overload
    }

    public List<StockMovement> getMovementsByProductId(int productId) throws SQLException { // [OOP: Abstraction] Filters stock movements for a specific product
        List<StockMovement> movements = new ArrayList<>(); // Initializes filtered result list
        for (StockMovement m : getAllMovements()) { // Iterates through all movements (newest first)
            if (m.getProductId() == productId) { // Matches target productId
                movements.add(m); // Adds matching movement to result list
            }
        }
        return movements; // Returns filtered movements
    }

    public List<StockMovement> getAllMovements() throws SQLException { // [OOP: Abstraction] Retrieves all stock movements in reverse chronological order
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all rows from CSV
        List<StockMovement> movements = new ArrayList<>(); // Initializes list of StockMovement models
        for (String[] r : rows) { // Maps each CSV row to a StockMovement object
            movements.add(new StockMovement( // Constructs StockMovement instance
                Integer.parseInt(r[0]), // Parses movement_id
                Integer.parseInt(r[1]), // Parses product_id
                Integer.parseInt(r[2]), // Parses change_amount
                r[3], // Extracts reason
                CsvStorage.parseNullableLong(r[4]), // Parses nullable reference_id
                Integer.parseInt(r[5]), // Parses created_by user ID
                CsvStorage.parseNullableDateTime(r[6]) // Parses nullable created_at timestamp
            ));
        }
        Collections.reverse(movements); // Reverses list so newest movements appear first
        return movements; // Returns all movements
    }
}
