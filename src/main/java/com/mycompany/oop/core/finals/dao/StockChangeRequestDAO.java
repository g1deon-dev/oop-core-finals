package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.StockChangeRequest;
import com.mycompany.oop.core.finals.model.StockChangeStatus;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Purpose: Data Access Object (DAO) for creating, querying, reviewing, and cancelling StockChangeRequest records in CSV storage.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private static constants (FILE, HEADERS) conceal the CSV filename and column schema.
 * - Abstraction: Exposes workflow-level persistence operations (createRequest, updateStatus, cancelRequest, queries)
 *   while hiding CSV file I/O, row mapping, and timestamp formatting.
 */
public class StockChangeRequestDAO { // [OOP: Abstraction] Provides persistence API for StockChangeRequest entities

    private static final String FILE = "stock_change_requests.csv"; // [OOP: Encapsulation] Private CSV filename constant
    private static final String[] HEADERS = { // [OOP: Encapsulation] Private CSV column headers
        "request_id", "product_id", "requested_quantity", "reason", "status", // Request details and status columns
        "requested_by", "reviewed_by", "review_notes", "created_at", "reviewed_at" // Audit and review metadata columns
    };

    public int createRequest(StockChangeRequest request) throws SQLException { // [OOP: Abstraction] Persists a new stock change request and returns its ID
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads existing request rows from CSV
        int id = CsvStorage.nextIntId(rows, 0); // Generates next sequential request ID
        LocalDateTime now = LocalDateTime.now(); // Captures current timestamp for created_at
        rows.add(new String[]{ // Appends new request row
            String.valueOf(id), // Stores request_id
            String.valueOf(request.getProductId()), // Stores target product_id
            String.valueOf(request.getRequestedQuantity()), // Stores requested quantity delta
            CsvStorage.str(request.getReason()), // Safely converts reason string
            request.getStatus().name(), // Stores StockChangeStatus enum name
            String.valueOf(request.getRequestedBy()), // Stores requester user ID
            "", // Leaves reviewed_by empty initially
            "", // Leaves review_notes empty initially
            now.toString(), // Stores creation timestamp
            "" // Leaves reviewed_at empty initially
        });
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Writes updated request rows to CSV
        return id; // Returns generated request ID
    }

    public StockChangeRequest getRequestById(int requestId) throws SQLException { // [OOP: Abstraction] Looks up a single request by ID
        for (StockChangeRequest r : getAllRequests()) { // Iterates through all requests
            if (r.getRequestId() == requestId) { // Matches requestId
                return r; // Returns matching StockChangeRequest
            }
        }
        return null; // Returns null if not found
    }

    public List<StockChangeRequest> getAllRequests() throws SQLException { // [OOP: Abstraction] Retrieves all requests in reverse chronological order
        List<StockChangeRequest> requests = new ArrayList<>(); // Initializes list of mapped requests
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Iterates over CSV rows
            requests.add(new StockChangeRequest( // Constructs StockChangeRequest model
                Integer.parseInt(r[0]), // Parses request_id
                Integer.parseInt(r[1]), // Parses product_id
                Integer.parseInt(r[2]), // Parses requested_quantity
                r[3], // Extracts reason
                StockChangeStatus.valueOf(r[4]), // Parses StockChangeStatus enum
                Integer.parseInt(r[5]), // Parses requested_by user ID
                CsvStorage.parseNullableInt(r[6]), // Parses nullable reviewed_by user ID
                r[7].isEmpty() ? null : r[7], // Converts empty review_notes to null
                CsvStorage.parseNullableDateTime(r[8]), // Parses nullable created_at timestamp
                CsvStorage.parseNullableDateTime(r[9]) // Parses nullable reviewed_at timestamp
            ));
        }
        Collections.reverse(requests); // Reverses list so newest requests appear first
        return requests; // Returns all requests
    }

    public List<StockChangeRequest> getRequestsByStatus(StockChangeStatus status) throws SQLException { // [OOP: Abstraction] Filters requests by StockChangeStatus
        List<StockChangeRequest> requests = new ArrayList<>(); // Initializes filtered result list
        for (StockChangeRequest r : getAllRequests()) { // Iterates through all requests
            if (r.getStatus() == status) { // Matches target status
                requests.add(r); // Adds matching request
            }
        }
        return requests; // Returns filtered requests
    }

    public void updateStatus(int requestId, StockChangeStatus newStatus, int reviewedBy, String reviewNotes) throws SQLException { // [OOP: Abstraction] Records review decision for a request
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all request rows
        boolean found = false; // Tracks whether request ID was found
        for (String[] r : rows) { // Searches for matching request_id
            if (Integer.parseInt(r[0]) == requestId) { // Matches request_id
                r[4] = newStatus.name(); // Updates status column
                r[6] = String.valueOf(reviewedBy); // Sets reviewed_by user ID
                r[7] = CsvStorage.str(reviewNotes); // Sets review_notes safely
                r[9] = LocalDateTime.now().toString(); // Records reviewed_at timestamp
                found = true; // Marks as found
                break; // Exits loop early
            }
        }
        if (!found) { // Checks if request ID was missing
            throw new SQLException("Stock change request not found: " + requestId); // Throws error when request does not exist
        }
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Saves updated rows back to CSV
    }

    public void cancelRequest(int requestId, int userId) throws SQLException { // [OOP: Abstraction] Cancels a PENDING request owned by the given user
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all request rows
        boolean updated = false; // Tracks whether cancellation succeeded
        for (String[] r : rows) { // Searches for matching eligible request
            if (Integer.parseInt(r[0]) == requestId // Matches request_id
                    && Integer.parseInt(r[5]) == userId // Verifies ownership by requested_by
                    && "PENDING".equals(r[4])) { // Ensures request is still PENDING
                r[4] = StockChangeStatus.CANCELLED.name(); // Sets status to CANCELLED
                updated = true; // Marks cancellation complete
                break; // Exits loop early
            }
        }
        if (!updated) { // Checks if no eligible request was cancelled
            throw new SQLException("Request could not be cancelled. It may not exist, belong to another user, or is no longer PENDING."); // Throws descriptive error
        }
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Persists cancellation to CSV
    }
}
