package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.PreOrder;
import com.mycompany.oop.core.finals.model.PreOrderStatus;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Purpose: Data Access Object (DAO) for creating, querying, and updating PreOrder records in CSV storage.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private static constants (FILE, HEADERS) hide the CSV file path and column structure.
 * - Abstraction: Exposes high-level pre-order persistence and query operations while hiding CSV I/O and parsing.
 * - Polymorphism (Method Overloading): Overloads createOrder and updateStatus to optionally accept a Connection.
 */
public class PreOrderDAO { // [OOP: Abstraction] Provides persistence API for PreOrder entities

    private static final String FILE = "pre_orders.csv"; // [OOP: Encapsulation] Private CSV filename constant
    private static final String[] HEADERS = { // [OOP: Encapsulation] Private CSV column headers
        "order_id", "customer_name", "contact_number", "bundle_id", "product_id", // Customer and item reference columns
        "quantity", "total_centavos", "status", "notes", "created_by", "created_at" // Quantity, pricing, status, and audit columns
    };

    public int createOrder(Connection conn, PreOrder order) throws SQLException { // [OOP: Polymorphism - Method Overloading] Overloaded method accepting Connection
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads existing pre-order rows from CSV
        int id = CsvStorage.nextIntId(rows, 0); // Generates next sequential order ID
        LocalDateTime now = order.getCreatedAt() != null ? order.getCreatedAt() : LocalDateTime.now(); // Uses provided timestamp or current time
        rows.add(new String[]{ // Appends new pre-order row
            String.valueOf(id), // Stores order_id
            CsvStorage.str(order.getCustomerName()), // Safely converts customer_name
            CsvStorage.str(order.getContactNumber()), // Safely converts contact_number
            CsvStorage.str(order.getBundleId()), // Safely converts nullable bundle_id
            CsvStorage.str(order.getProductId()), // Safely converts nullable product_id
            String.valueOf(order.getQuantity()), // Stores order quantity
            String.valueOf(order.getTotalCentavos()), // Stores total price in centavos
            order.getStatus().name(), // Stores PreOrderStatus enum name
            CsvStorage.str(order.getNotes()), // Safely converts notes
            String.valueOf(order.getCreatedBy()), // Stores creator user ID
            now.toString() // Formats creation timestamp as string
        });
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Persists updated pre-order rows to CSV
        return id; // Returns generated order ID
    }

    public int createOrder(PreOrder order) throws SQLException { // [OOP: Polymorphism - Method Overloading] Convenience overload without Connection
        return createOrder(null, order); // Delegates to two-argument createOrder
    }

    public boolean updateStatus(Connection conn, int orderId, PreOrderStatus newStatus) throws SQLException { // [OOP: Polymorphism - Method Overloading] Overloaded method accepting Connection
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all pre-order rows
        boolean found = false; // Tracks whether order ID was located
        for (String[] r : rows) { // Searches for matching order_id
            if (Integer.parseInt(r[0]) == orderId) { // Compares parsed order_id
                r[7] = newStatus.name(); // Updates status column
                found = true; // Marks as found
                break; // Exits loop early
            }
        }
        if (found) { // Persists changes only if order existed
            CsvStorage.writeAllRows(FILE, HEADERS, rows); // Writes updated rows back to CSV
        }
        return found; // Returns whether the order was updated
    }

    public boolean updateStatus(int orderId, PreOrderStatus newStatus) throws SQLException { // [OOP: Polymorphism - Method Overloading] Convenience overload without Connection
        return updateStatus(null, orderId, newStatus); // Delegates to three-argument updateStatus
    }

    public PreOrder getOrderById(int orderId) throws SQLException { // [OOP: Abstraction] Looks up a pre-order by ID
        for (PreOrder o : getAllOrders()) { // Iterates through all pre-orders
            if (o.getOrderId() == orderId) { // Matches orderId
                return o; // Returns matching PreOrder
            }
        }
        return null; // Returns null if not found
    }

    public List<PreOrder> getAllOrders() throws SQLException { // [OOP: Abstraction] Retrieves all pre-orders in reverse chronological order
        List<PreOrder> result = new ArrayList<>(); // Initializes list of PreOrder models
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Maps each CSV row to a PreOrder
            result.add(new PreOrder( // Constructs PreOrder instance
                Integer.parseInt(r[0]), // Parses order_id
                r[1], // Extracts customer_name
                r[2], // Extracts contact_number
                CsvStorage.parseNullableInt(r[3]), // Parses nullable bundle_id
                CsvStorage.parseNullableInt(r[4]), // Parses nullable product_id
                Integer.parseInt(r[5]), // Parses quantity
                Long.parseLong(r[6]), // Parses total_centavos
                PreOrderStatus.valueOf(r[7]), // Parses PreOrderStatus enum
                r[8], // Extracts notes
                Integer.parseInt(r[9]), // Parses created_by user ID
                CsvStorage.parseNullableDateTime(r[10]) // Parses nullable created_at timestamp
            ));
        }
        Collections.reverse(result); // Reverses list so newest pre-orders appear first
        return result; // Returns all pre-orders
    }

    public List<PreOrder> getOrdersByStatus(PreOrderStatus status) throws SQLException { // [OOP: Abstraction] Filters pre-orders by PreOrderStatus
        List<PreOrder> result = new ArrayList<>(); // Initializes filtered result list
        for (PreOrder o : getAllOrders()) { // Iterates through all pre-orders
            if (o.getStatus() == status) { // Matches target status
                result.add(o); // Adds matching pre-order
            }
        }
        return result; // Returns filtered pre-orders
    }
}
