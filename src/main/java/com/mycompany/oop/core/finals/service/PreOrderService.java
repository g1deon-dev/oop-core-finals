package com.mycompany.oop.core.finals.service;

import com.mycompany.oop.core.finals.dao.PreOrderDAO;
import com.mycompany.oop.core.finals.model.PreOrder;
import com.mycompany.oop.core.finals.model.PreOrderStatus;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;

import java.sql.SQLException;
import java.util.List;

/**
 * Business-logic layer for the pre-order module.
 *
 * Access rules:
 *   • All logged-in roles may create pre-orders and view the list.
 *   • Only CHAIRPERSON / BUSINESS_MANAGER may change status
 *     (mark READY, FULFILLED, or CANCELLED).
 *   • The staff member who created an order can cancel their own
 *     PENDING order without needing admin rights.
 *
 * OOP Pillars & Concepts Used:
 *   - Encapsulation: Private final dependencies and private helper methods
 *     (`getExistingOrder`, `transitionStatus`, `isAdmin`) hide internal state and guards.
 *   - Abstraction: Exposes high-level pre-order operations while hiding SQL/DAO
 *     persistence and role-based authorization details from callers.
 *   - Composition: Has-a relationship with `PreOrderDAO`, `AuthorizationService`,
 *     and `UserSession` to delegate data access and security checks.
 *   - Polymorphism (Interface/Supertype References): Uses the `List` interface
 *     as return types for query methods.
 */
public class PreOrderService {

    private final PreOrderDAO preOrderDAO; // [OOP: Encapsulation & Composition] Private DAO dependency for pre-order persistence
    private final AuthorizationService auth; // [OOP: Encapsulation & Composition] Private authorization service for role checks
    private final UserSession session; // [OOP: Encapsulation & Composition] Private session reference for current user context

    public PreOrderService(AuthorizationService auth, UserSession session) { // Constructs service with injected security dependencies
        this.preOrderDAO = new PreOrderDAO(); // [OOP: Composition] Instantiates the owned PreOrderDAO instance
        this.auth = auth; // Stores injected AuthorizationService reference
        this.session = session; // Stores injected UserSession reference
    }

    // ── Create ───────────────────────────────────────────────────────────────

    /**
     * Creates a new pre-order.
     * Any logged-in staff member may enter orders.
     *
     * @param customerName  Name of the student/customer
     * @param contactNumber Contact number (can be null/empty)
     * @param bundleId      Null if ordering a standalone product
     * @param productId     Null if ordering a bundle
     * @param quantity      Must be > 0
     * @param totalCentavos Price × qty in centavos (caller computes this)
     * @param notes         Optional notes
     * @return generated order_id
     */
    public int createPreOrder(String customerName, // [OOP: Abstraction] Public service method hiding validation and persistence
                              String contactNumber, // Optional customer contact number
                              Integer bundleId, // Optional bundle ID (null if standalone product)
                              Integer productId, // Optional product ID (null if bundle)
                              int quantity, // Quantity ordered
                              long totalCentavos, // Total price in centavos
                              String notes) // Optional order notes
            throws SQLException { // Propagates database errors to caller

        auth.requireSalesAccess(); // all 3 roles allowed; enforces sales access permission

        if (customerName == null || customerName.isBlank()) { // Validates customer name is present
            throw new IllegalArgumentException("Customer name is required."); // Rejects blank customer name
        }
        if (bundleId == null && productId == null) { // Ensures at least one target item is specified
            throw new IllegalArgumentException( // Throws validation error when both IDs are null
                "Pre-order must reference either a bundle or a product."); // Descriptive error message
        }
        if (bundleId != null && productId != null) { // Ensures order is not ambiguously both bundle and product
            throw new IllegalArgumentException( // Throws validation error when both IDs are provided
                "Pre-order must reference a bundle OR a product, not both."); // Descriptive error message
        }
        if (quantity <= 0) { // Validates positive order quantity
            throw new IllegalArgumentException("Quantity must be greater than zero."); // Rejects non-positive quantity
        }
        if (totalCentavos < 0) { // Validates non-negative total amount
            throw new IllegalArgumentException("Total cannot be negative."); // Rejects negative total
        }

        int userId = session.getCurrentUser().getUserId(); // Retrieves ID of the currently logged-in user

        PreOrder order = new PreOrder( // Constructs a sanitized PreOrder domain model
            customerName.trim(), // Trims leading/trailing whitespace from customer name
            contactNumber == null ? "" : contactNumber.trim(), // Normalizes null contact number to empty string
            bundleId, // Sets bundle reference
            productId, // Sets product reference
            quantity, // Sets validated quantity
            totalCentavos, // Sets total centavos
            notes == null ? "" : notes.trim(), // Normalizes null notes to empty string
            userId // Records creator user ID
        );

        return preOrderDAO.createOrder(order); // Delegates insertion to DAO and returns generated order ID
    }

    // ── Status transitions ───────────────────────────────────────────────────

    /**
     * Admin marks the order as READY (items set aside for pick-up).
     */
    public void markReady(int orderId) throws SQLException { // Marks a pending pre-order as ready for pickup
        auth.requireProductManagementAccess(); // admin only; restricts status change to management roles
        transitionStatus(orderId, PreOrderStatus.PENDING, PreOrderStatus.READY, // Delegates guarded transition from PENDING to READY
            "Order must be PENDING to mark it READY."); // Error message if order is not PENDING
    }

    /**
     * Admin marks the order as FULFILLED (handed to customer).
     * Note: actual stock deduction should happen through SalesService.recordSale().
     * Call that before or after this depending on your GUI flow.
     */
    public void fulfillOrder(int orderId) throws SQLException { // Marks a pre-order as fulfilled
        auth.requireProductManagementAccess(); // admin only; restricts fulfillment to management roles
        // Allow transition from PENDING or READY → FULFILLED
        PreOrder order = getExistingOrder(orderId); // Fetches existing order or throws if missing
        if (order.getStatus() == PreOrderStatus.CANCELLED || // Checks if order is already cancelled
            order.getStatus() == PreOrderStatus.FULFILLED) { // Checks if order is already fulfilled
            throw new IllegalStateException( // Prevents invalid state transition
                "Cannot fulfil an order that is already " + order.getStatus() + "."); // Includes current status in error
        }
        preOrderDAO.updateStatus(orderId, PreOrderStatus.FULFILLED); // Persists FULFILLED status via DAO
    }

    /**
     * Cancels a pre-order.
     * Admin can cancel any PENDING or READY order.
     * The order creator can cancel their own PENDING order.
     */
    public void cancelOrder(int orderId) throws SQLException { // Cancels an eligible pre-order
        auth.requireLogin(); // Ensures a user is logged in

        PreOrder order = getExistingOrder(orderId); // Fetches existing order or throws if not found

        if (order.getStatus() == PreOrderStatus.FULFILLED) { // Guards against cancelling fulfilled orders
            throw new IllegalStateException("Cannot cancel a fulfilled order."); // Rejects cancellation of fulfilled order
        }
        if (order.getStatus() == PreOrderStatus.CANCELLED) { // Guards against duplicate cancellation
            throw new IllegalStateException("Order is already cancelled."); // Rejects already-cancelled order
        }

        int currentUserId = session.getCurrentUser().getUserId(); // Gets ID of current user
        boolean isAdmin = isAdmin(); // Checks if current user holds an admin role
        boolean isOwner = order.getCreatedBy() == currentUserId; // Checks if current user created this order

        if (!isAdmin && !isOwner) { // Denies access if user is neither admin nor order creator
            throw new SecurityException( // Throws security exception for unauthorized cancellation
                "You can only cancel orders that you created."); // Descriptive security message
        }

        // Non-admins can only cancel PENDING orders, not READY ones
        if (!isAdmin && order.getStatus() != PreOrderStatus.PENDING) { // Restricts non-admins to PENDING orders only
            throw new IllegalStateException( // Rejects cancellation of READY order by non-admin
                "You can only cancel your order while it is PENDING."); // Descriptive state error
        }

        preOrderDAO.updateStatus(orderId, PreOrderStatus.CANCELLED); // Persists CANCELLED status via DAO
    }

    // ── Queries ──────────────────────────────────────────────────────────────

    public List<PreOrder> getAllOrders() throws SQLException { // [OOP: Polymorphism] Returns all pre-orders as a List interface
        auth.requireSalesAccess(); // Verifies sales view access
        return preOrderDAO.getAllOrders(); // Delegates query to DAO
    }

    public List<PreOrder> getPendingOrders() throws SQLException { // [OOP: Polymorphism] Returns only PENDING pre-orders
        auth.requireSalesAccess(); // Verifies sales view access
        return preOrderDAO.getOrdersByStatus(PreOrderStatus.PENDING); // Queries DAO filtered by PENDING status
    }

    public List<PreOrder> getReadyOrders() throws SQLException { // [OOP: Polymorphism] Returns only READY pre-orders
        auth.requireSalesAccess(); // Verifies sales view access
        return preOrderDAO.getOrdersByStatus(PreOrderStatus.READY); // Queries DAO filtered by READY status
    }

    public List<PreOrder> getOrdersByStatus(PreOrderStatus status) throws SQLException { // [OOP: Polymorphism] Returns pre-orders matching a given status
        auth.requireSalesAccess(); // Verifies sales view access
        return preOrderDAO.getOrdersByStatus(status); // Delegates status-filtered query to DAO
    }

    public PreOrder getOrderById(int orderId) throws SQLException { // Retrieves a single pre-order by ID
        auth.requireSalesAccess(); // Verifies sales view access
        return getExistingOrder(orderId); // Fetches order and validates existence
    }

    // ── Internal helpers ─────────────────────────────────────────────────────

    /** Fetches the order and throws if it doesn't exist. */
    private PreOrder getExistingOrder(int orderId) throws SQLException { // [OOP: Encapsulation] Private helper to load and validate order existence
        PreOrder order = preOrderDAO.getOrderById(orderId); // Queries DAO for order by ID
        if (order == null) { // Checks if order was not found
            throw new IllegalArgumentException("Pre-order ID " + orderId + " not found."); // Throws error with missing ID
        }
        return order; // Returns found PreOrder instance
    }

    /** Status transition guard: checks currentStatus before updating. */
    private void transitionStatus(int orderId, // [OOP: Encapsulation] Private helper enforcing valid status transitions
                                  PreOrderStatus expectedCurrent, // Required current status
                                  PreOrderStatus next, // Target status to transition into
                                  String errorMsg) throws SQLException { // Custom error message on mismatch
        PreOrder order = getExistingOrder(orderId); // Loads existing order
        if (order.getStatus() != expectedCurrent) { // Verifies order is in expected state
            throw new IllegalStateException(errorMsg // Throws state error with current status appended
                + " Current status: " + order.getStatus()); // Appends actual status
        }
        preOrderDAO.updateStatus(orderId, next); // Updates status in database via DAO
    }

    private boolean isAdmin() { // [OOP: Encapsulation] Private helper determining if current user has admin privileges
        var role = session.getCurrentUser().getRole(); // Retrieves current user's role
        return switch (role) { // Evaluates role using switch expression
            case CHAIRPERSON, BUSINESS_MANAGER -> true; // Grants admin status to Chairperson and Business Manager
            default -> false; // Denies admin status to other roles
        };
    }
}
