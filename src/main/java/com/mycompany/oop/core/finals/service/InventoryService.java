package com.mycompany.oop.core.finals.service;

import com.mycompany.oop.core.finals.dao.ProductDAO;
import com.mycompany.oop.core.finals.dao.StockChangeRequestDAO;
import com.mycompany.oop.core.finals.dao.StockMovementDAO;
import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.model.StockChangeRequest;
import com.mycompany.oop.core.finals.model.StockChangeStatus;
import com.mycompany.oop.core.finals.model.StockMovement;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer coordinating inventory adjustments, stock-change approval workflows,
 * audit-logged product lifecycle actions, and inventory dashboard metrics.
 *
 * OOP Pillars & Concepts Used:
 *   - Encapsulation: Private final DAO and security fields hide internal persistence
 *     and session state from callers.
 *   - Abstraction: Abstracts multi-DAO workflows (updating stock + recording audit
 *     `StockMovement`s + updating `StockChangeRequest`s) behind cohesive methods.
 *   - Composition: Has-a relationship with `StockChangeRequestDAO`, `StockMovementDAO`,
 *     `ProductDAO`, `AuthorizationService`, and `UserSession`.
 *   - Polymorphism (Interface/Supertype References): Uses `List` interface return
 *     types for request, movement, and product queries.
 */
public class InventoryService {

    private final StockChangeRequestDAO requestDAO; // [OOP: Encapsulation & Composition] Private DAO for stock change requests
    private final StockMovementDAO movementDAO; // [OOP: Encapsulation & Composition] Private DAO for inventory audit movements
    private final ProductDAO productDAO; // [OOP: Encapsulation & Composition] Private DAO for product stock updates
    private final AuthorizationService authorizationService; // [OOP: Encapsulation & Composition] Private service for role checks
    private final UserSession session; // [OOP: Encapsulation & Composition] Private session reference for user attribution

    public InventoryService(AuthorizationService authorizationService, UserSession session) { // Constructs InventoryService with security dependencies
        if (authorizationService == null || session == null) { // Validates required dependencies are non-null
            throw new IllegalArgumentException("Authorization service and user session cannot be null."); // Rejects null dependencies
        }
        this.requestDAO = new StockChangeRequestDAO(); // [OOP: Composition] Instantiates owned StockChangeRequestDAO
        this.movementDAO = new StockMovementDAO(); // [OOP: Composition] Instantiates owned StockMovementDAO
        this.productDAO = new ProductDAO(); // [OOP: Composition] Instantiates owned ProductDAO
        this.authorizationService = authorizationService; // Stores injected AuthorizationService
        this.session = session; // Stores injected UserSession
    }

    // Submit a stock change request (Committee Staff or Admin)
    public int submitStockChangeRequest(int productId, int quantity, String reason) throws SQLException { // [OOP: Abstraction] Creates a new pending stock-change request
        authorizationService.requireLogin(); // Ensures user is logged in

        if (productId <= 0) { // Validates positive product ID
            throw new IllegalArgumentException("Invalid product ID."); // Rejects non-positive product ID
        }
        if (quantity <= 0) { // Validates positive requested quantity
            throw new IllegalArgumentException("Requested quantity must be greater than zero."); // Rejects non-positive quantity
        }
        if (reason == null || reason.isBlank()) { // Validates non-blank request reason
            throw new IllegalArgumentException("Reason for stock change request is required."); // Rejects missing reason
        }

        Product product = productDAO.getProductById(productId); // Fetches target product
        if (product == null || !product.isActive()) { // Ensures product exists and is active
            throw new IllegalArgumentException("Product does not exist or is inactive."); // Rejects missing or inactive product
        }

        int currentUserId = session.getCurrentUser().getUserId(); // Retrieves requester user ID
        StockChangeRequest request = new StockChangeRequest(productId, quantity, reason.trim(), currentUserId); // Constructs StockChangeRequest model

        return requestDAO.createRequest(request); // Persists request via DAO and returns generated ID
    }

    // Direct restock by Admin, automatically logged in Stock Movements
    public void restockProduct(int productId, int quantityToAdd) throws SQLException { // Convenience method for positive stock restock
        if (quantityToAdd <= 0) { // Validates positive restock quantity
            throw new IllegalArgumentException("Quantity to add must be greater than zero."); // Rejects non-positive quantity
        }
        adjustStock(productId, quantityToAdd, "RESTOCK"); // Delegates to adjustStock with RESTOCK reason
    }

    // Direct stock adjustment (+/-) by Admin, automatically logged in Stock Movements
    public void adjustStock(int productId, int delta, String reason) throws SQLException { // [OOP: Abstraction] Adjusts stock and records audit movement
        authorizationService.requireProductManagementAccess(); // Restricts direct stock adjustments to management roles

        if (productId <= 0) { // Validates positive product ID
            throw new IllegalArgumentException("Invalid product ID."); // Rejects non-positive product ID
        }
        if (delta == 0) { // Rejects no-op zero adjustment
            throw new IllegalArgumentException("Stock adjustment cannot be zero."); // Throws validation error
        }

        Product existing = productDAO.getProductById(productId); // Fetches target product
        if (existing == null || !existing.isActive()) { // Ensures product exists and is active
            throw new IllegalArgumentException("Product does not exist or is inactive."); // Rejects missing or inactive product
        }
        if (existing.getQuantity() + delta < 0) { // Prevents stock from dropping below zero
            throw new IllegalArgumentException( // Throws insufficient stock error
                "Insufficient stock. Current quantity is " + existing.getQuantity() + "." // Includes current stock count
            );
        }

        String defaultReason = delta > 0 ? "RESTOCK" : "STOCK_DEDUCTION"; // Chooses default audit label from delta sign
        String finalReason = (reason != null && !reason.isBlank()) // Checks if custom reason was provided
            ? defaultReason + ": " + reason.trim() // Prepends default label to custom reason
            : defaultReason; // Falls back to default label

        int currentUserId = session.getCurrentUser().getUserId(); // Retrieves acting admin user ID

        productDAO.adjustStock(null, productId, delta); // Updates product stock quantity in database
        movementDAO.recordMovement(null, new StockMovement( // Records audit trail entry in StockMovementDAO
            productId, // Target product ID
            delta, // Signed quantity change
            finalReason, // Formatted audit reason
            null, // No associated request ID
            currentUserId // Acting user ID
        ));
    }

    // Add a product and record its creation in the Audit Log
    public void addProductWithAudit(Product product) throws SQLException { // Creates a product and logs initial stock in audit trail
        authorizationService.requireProductManagementAccess(); // Restricts product creation to management roles

        if (product == null) { // Guards against null product argument
            throw new IllegalArgumentException("Product cannot be null."); // Rejects null product
        }
        if (product.getProductName() == null || product.getProductName().isBlank()) { // Validates non-blank product name
            throw new IllegalArgumentException("Product name is required."); // Rejects missing name
        }
        if (product.getPriceCentavos() < 0) { // Validates non-negative price
            throw new IllegalArgumentException("Price cannot be negative."); // Rejects negative price
        }
        if (product.getQuantity() < 0) { // Validates non-negative initial quantity
            throw new IllegalArgumentException("Quantity cannot be negative."); // Rejects negative quantity
        }
        if (product.getLowStockThreshold() < 0) { // Validates non-negative low-stock threshold
            throw new IllegalArgumentException("Low-stock threshold cannot be negative."); // Rejects negative threshold
        }

        String name = product.getProductName().trim(); // Trims whitespace from product name
        if (productDAO.productNameExists(name)) { // Checks for duplicate product name
            throw new IllegalArgumentException("A product with this name already exists."); // Rejects duplicate name
        }

        Product cleaned = new Product(0, name, product.getPriceCentavos(), product.getQuantity(), product.getLowStockThreshold(), true); // Builds sanitized active Product
        int newId = productDAO.addProductAndReturnId(cleaned); // Inserts product and retrieves generated ID
        if (newId > 0) { // Records audit movement if insert succeeded
            int currentUserId = session.getCurrentUser().getUserId(); // Retrieves acting user ID
            movementDAO.recordMovement(new StockMovement( // Logs PRODUCT_ADDED movement
                newId, // Newly generated product ID
                cleaned.getQuantity(), // Initial stock quantity
                "PRODUCT_ADDED: " + name, // Descriptive audit label
                null, // No associated request ID
                currentUserId // Acting user ID
            ));
        }
    }

    // Deactivate (soft-delete) a product and record it in the Audit Log
    public void deactivateProductWithAudit(int productId) throws SQLException { // Soft-deletes product and records audit movement
        authorizationService.requireProductManagementAccess(); // Restricts deactivation to management roles
        if (productId <= 0) { // Validates positive product ID
            throw new IllegalArgumentException("Invalid product ID."); // Rejects non-positive ID
        }
        Product existing = productDAO.getProductById(productId); // Looks up product name for audit label
        productDAO.deactivateProduct(productId); // Marks product inactive in database
        int currentUserId = session.getCurrentUser().getUserId(); // Retrieves acting user ID
        String label = existing != null ? existing.getProductName() : ("#" + productId); // Formats product label for audit log
        movementDAO.recordMovement(new StockMovement( // Logs PRODUCT_DELETED audit movement
            productId, // Deactivated product ID
            0, // Zero stock delta
            "PRODUCT_DELETED: " + label, // Descriptive audit label
            null, // No associated request ID
            currentUserId // Acting user ID
        ));
    }

    // Reactivate a product and record it in the Audit Log
    public void reactivateProductWithAudit(int productId) throws SQLException { // Reactivates product and records audit movement
        authorizationService.requireProductManagementAccess(); // Restricts reactivation to management roles
        if (productId <= 0) { // Validates positive product ID
            throw new IllegalArgumentException("Invalid product ID."); // Rejects non-positive ID
        }
        Product existing = productDAO.getProductById(productId); // Looks up product name for audit label
        productDAO.reactivateProduct(productId); // Marks product active in database
        int currentUserId = session.getCurrentUser().getUserId(); // Retrieves acting user ID
        String label = existing != null ? existing.getProductName() : ("#" + productId); // Formats product label for audit log
        movementDAO.recordMovement(new StockMovement( // Logs PRODUCT_REACTIVATED audit movement
            productId, // Reactivated product ID
            0, // Zero stock delta
            "PRODUCT_REACTIVATED: " + label, // Descriptive audit label
            null, // No associated request ID
            currentUserId // Acting user ID
        ));
    }

    // Approve a request (Admin only)
    public void approveStockChangeRequest(int requestId, String reviewNotes) throws SQLException { // Approves a pending stock-change request
        authorizationService.requireProductManagementAccess(); // Restricts approval to management roles

        StockChangeRequest request = requestDAO.getRequestById(requestId); // Fetches request by ID
        if (request == null) { // Checks if request exists
            throw new IllegalArgumentException("Request not found: " + requestId); // Throws error for missing request
        }
        if (request.getStatus() != StockChangeStatus.PENDING) { // Enforces PENDING -> APPROVED precondition
            throw new IllegalStateException("Only PENDING requests can be approved. Current status: " + request.getStatus()); // Rejects non-pending request
        }

        int currentUserId = session.getCurrentUser().getUserId(); // Retrieves reviewing admin user ID
        String notes = (reviewNotes != null && !reviewNotes.isBlank()) ? reviewNotes.trim() : "Approved"; // Defaults blank review notes to "Approved"

        requestDAO.updateStatus(requestId, StockChangeStatus.APPROVED, currentUserId, notes); // Updates request status to APPROVED
    }

    // Reject a request (Admin only)
    public void rejectStockChangeRequest(int requestId, String reviewNotes) throws SQLException { // Rejects a pending stock-change request
        authorizationService.requireProductManagementAccess(); // Restricts rejection to management roles

        StockChangeRequest request = requestDAO.getRequestById(requestId); // Fetches request by ID
        if (request == null) { // Checks if request exists
            throw new IllegalArgumentException("Request not found: " + requestId); // Throws error for missing request
        }
        if (request.getStatus() != StockChangeStatus.PENDING) { // Enforces PENDING -> REJECTED precondition
            throw new IllegalStateException("Only PENDING requests can be rejected. Current status: " + request.getStatus()); // Rejects non-pending request
        }

        int currentUserId = session.getCurrentUser().getUserId(); // Retrieves reviewing admin user ID
        String notes = (reviewNotes != null && !reviewNotes.isBlank()) ? reviewNotes.trim() : "Rejected"; // Defaults blank review notes to "Rejected"

        requestDAO.updateStatus(requestId, StockChangeStatus.REJECTED, currentUserId, notes); // Updates request status to REJECTED
    }

    // Mark physical shipment received and automatically increase inventory stock (Staff or Admin)
    public void receiveStockChangeRequest(int requestId) throws SQLException { // Receives an approved request into inventory
        authorizationService.requireLogin(); // Allows any logged-in staff or admin to confirm receipt

        StockChangeRequest request = requestDAO.getRequestById(requestId); // Fetches request by ID
        if (request == null) { // Checks if request exists
            throw new IllegalArgumentException("Request not found: " + requestId); // Throws error for missing request
        }
        if (request.getStatus() != StockChangeStatus.APPROVED) { // Enforces APPROVED -> RECEIVED precondition
            throw new IllegalStateException("Only APPROVED requests can be received into inventory. Current status: " + request.getStatus()); // Rejects unapproved request
        }

        int currentUserId = session.getCurrentUser().getUserId(); // Retrieves receiving user ID

        productDAO.restockProduct(request.getProductId(), request.getRequestedQuantity()); // Increments product stock by requested quantity
        StockMovement movement = new StockMovement( // Constructs audit movement for fulfilled request
            request.getProductId(), // Target product ID
            request.getRequestedQuantity(), // Positive quantity received
            "REQUEST_FULFILLED", // Audit reason tag
            (long) requestId, // Links movement to stock-change request ID
            currentUserId // Receiving user ID
        );
        movementDAO.recordMovement(null, movement); // Persists audit movement via StockMovementDAO
        requestDAO.updateStatus(requestId, StockChangeStatus.RECEIVED, currentUserId, "Received into inventory"); // Marks request as RECEIVED
    }

    // Cancel a pending request by the requester
    public void cancelStockChangeRequest(int requestId) throws SQLException { // Allows requester to cancel their pending request
        authorizationService.requireLogin(); // Ensures user is logged in
        int currentUserId = session.getCurrentUser().getUserId(); // Retrieves current user ID
        requestDAO.cancelRequest(requestId, currentUserId); // Delegates owner-checked cancellation to DAO
    }

    // Get all requests
    public List<StockChangeRequest> getAllRequests() throws SQLException { // [OOP: Polymorphism] Returns all stock-change requests via List interface
        authorizationService.requireLogin(); // Ensures user is logged in
        return requestDAO.getAllRequests(); // Delegates query to StockChangeRequestDAO
    }

    // Get pending requests (useful for Admin approval dashboard)
    public List<StockChangeRequest> getPendingRequests() throws SQLException { // [OOP: Polymorphism] Returns only PENDING stock-change requests
        authorizationService.requireLogin(); // Ensures user is logged in
        return requestDAO.getRequestsByStatus(StockChangeStatus.PENDING); // Queries DAO filtered by PENDING status
    }

    // Get audit movements for a product
    public List<StockMovement> getMovementsByProductId(int productId) throws SQLException { // [OOP: Polymorphism] Returns audit movements for one product
        authorizationService.requireProductViewAccess(); // Enforces product view permission
        return movementDAO.getMovementsByProductId(productId); // Delegates query to StockMovementDAO
    }

    // Get all movements
    public List<StockMovement> getAllMovements() throws SQLException { // [OOP: Polymorphism] Returns all inventory audit movements
        authorizationService.requireProductViewAccess(); // Enforces product view permission
        return movementDAO.getAllMovements(); // Delegates query to StockMovementDAO
    }

    // Dashboard metric: Total active products count
    public int getTotalProductCount() throws SQLException { // Computes total count of active products
        authorizationService.requireProductViewAccess(); // Enforces product view permission
        return productDAO.getAllProducts().size(); // Returns size of active product list
    }

    // Dashboard metric: Total inventory units across active products
    public int getTotalStockUnits() throws SQLException { // Sums stock units across all active products
        authorizationService.requireProductViewAccess(); // Enforces product view permission
        return productDAO.getAllProducts().stream() // Streams active products
                .mapToInt(Product::getQuantity) // Maps each Product to its quantity
                .sum(); // Sums all quantities
    }

    // Dashboard metric: Total count of low-stock products
    public int getLowStockCount() throws SQLException { // Counts active products at or below low-stock threshold
        authorizationService.requireProductViewAccess(); // Enforces product view permission
        List<Product> products = productDAO.getAllProducts(); // [OOP: Polymorphism] Fetches active products via List interface
        int count = 0; // Counter for low-stock products
        for (Product p : products) { // Iterates through each active product
            if (p.getQuantity() <= p.getLowStockThreshold()) { // Checks low-stock condition
                count++; // Increments low-stock counter
            }
        }
        return count; // Returns total low-stock count
    }
}
