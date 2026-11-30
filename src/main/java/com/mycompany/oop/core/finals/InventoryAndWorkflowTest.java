package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.model.*;
import com.mycompany.oop.core.finals.security.*;
import com.mycompany.oop.core.finals.service.*;

import java.util.List;

/**
 * Purpose: Integration test covering inventory RBAC permissions, admin direct restock with audit logging, the stock-change request workflow (PENDING -> APPROVED -> RECEIVED), request cancellation, and dashboard aggregations.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Hides database queries, authorization, and audit trail logging behind ProductService, InventoryService, AuthorizationService, and UserDAO, plus private helper check().
 * - Encapsulation: Isolates assertion logic in private static check(), manages active user state via UserSession, and reads model fields via public getters.
 * - Polymorphism (Interface Reference & Lambda): Uses List<Product>, List<StockMovement> interfaces and Predicate lambdas in stream().filter(...).
 * - Composition / Object Collaboration: Orchestrates UserSession, AuthorizationService, ProductService, InventoryService, UserDAO, and domain models.
 */
public class InventoryAndWorkflowTest { // Integration test class for inventory operations and stock-change workflows

    private static void check(boolean condition, String message) { // [OOP: Encapsulation, Abstraction] Private assertion helper for verifying test conditions
        if (!condition) { // Checks whether assertion failed
            throw new RuntimeException("FAILED: " + message); // Throws RuntimeException with failure details
        }
        System.out.println("  [PASS] " + message); // Logs passing check
    }

    public static void main(String[] args) { // Program entry point for inventory and workflow integration tests
        System.out.println("=================================================="); // Prints top banner border
        System.out.println(" INVENTORY & WORKFLOW INTEGRATION TEST"); // Prints test suite title
        System.out.println("=================================================="); // Prints bottom banner border

        UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Creates UserSession to manage active user context
        AuthorizationService authService = new AuthorizationService(session); // [OOP: Abstraction, Composition] Instantiates AuthorizationService with session
        ProductService productService = new ProductService(authService); // [OOP: Abstraction, Composition] Instantiates ProductService with authService
        InventoryService inventoryService = new InventoryService(authService, session); // [OOP: Abstraction, Composition] Instantiates InventoryService with authService and session

        try { // Begins try block covering all 5 inventory/workflow tests
            // Ensure test users exist in the database for foreign key integrity
            com.mycompany.oop.core.finals.dao.UserDAO userDAO = new com.mycompany.oop.core.finals.dao.UserDAO(); // [OOP: Abstraction, Composition] Instantiates UserDAO via fully qualified name
            if (userDAO.findByUsername("admin_test") == null) { // Checks if admin_test exists
                userDAO.createUser("admin_test", "Admin Tester", "hash", "salt", UserRole.CHAIRPERSON); // Creates CHAIRPERSON test user if missing
            }
            if (userDAO.findByUsername("staff_test") == null) { // Checks if staff_test exists
                userDAO.createUser("staff_test", "Staff Tester", "hash", "salt", UserRole.COMMITTEE_STAFF); // Creates COMMITTEE_STAFF test user if missing
            }

            User adminUser = userDAO.findByUsername("admin_test"); // Loads admin_test User entity
            User staffUser = userDAO.findByUsername("staff_test"); // Loads staff_test User entity
            // ----------------------------------------------------
            // TEST 1: Committee Staff View Permissions
            // ----------------------------------------------------
            System.out.println("\n--- TEST 1: Committee Staff View & Search Access ---"); // Prints Test 1 header
            session.startSession(staffUser); // [OOP: Encapsulation] Starts session as COMMITTEE_STAFF

            List<Product> products = productService.getAllProducts(); // [OOP: Polymorphism] Fetches all products into List<Product>
            check(products != null, "Staff can view product list without SecurityException"); // Verifies staff can list products

            if (!products.isEmpty()) { // Runs detail/search checks when at least one product exists
                Product first = products.get(0); // Selects first product in catalog
                Product fetched = productService.getProductById(first.getProductId()); // [OOP: Encapsulation] Fetches product by ID using getter
                check(fetched != null && fetched.getProductId() == first.getProductId(), // [OOP: Encapsulation] Verifies fetched product ID matches
                      "Staff can fetch product by ID (" + first.getProductName() + ")"); // Assertion message

                List<Product> searchResults = productService.searchProducts(first.getProductName().substring(0, Math.min(3, first.getProductName().length()))); // Searches using first 3 chars of product name
                check(!searchResults.isEmpty(), "Staff can search products without permission error"); // Verifies search returned results
            }

            // Verify Staff CANNOT restock or add product
            boolean blockedFromRestock = false; // Tracks whether staff direct restock is blocked
            try { // Attempts admin-only restockProduct() as staff
                productService.restockProduct(1, 10); // Expected to throw SecurityException
            } catch (SecurityException se) { // Catches expected SecurityException
                blockedFromRestock = true; // Confirms RBAC blocked staff
            }
            check(blockedFromRestock, "Staff is correctly blocked from direct restocking (SecurityException)"); // Asserts restock was blocked

            // ----------------------------------------------------
            // TEST 2: Admin Direct Restock & Audit Trail
            // ----------------------------------------------------
            System.out.println("\n--- TEST 2: Admin Direct Restock & Audit Logging ---"); // Prints Test 2 header
            session.startSession(adminUser); // [OOP: Encapsulation] Switches session to CHAIRPERSON

            if (products.isEmpty()) { // Seeds a test product if database has none
                System.out.println("No products found in DB to restock. Creating a test product..."); // Logs seed creation
                String testName = "Test Item " + (System.currentTimeMillis() % 100000); // Generates unique product name
                productService.addProduct(new Product(0, testName, 15000, 10, 5, true)); // Inserts seed Product via ProductService
                products = productService.getAllProducts(); // Reloads product list
            }

            Product testProduct = products.get(0); // Selects target product for restock testing
            int targetId = testProduct.getProductId(); // [OOP: Encapsulation] Reads target product ID via getter
            int initialStock = productService.getProductById(targetId).getQuantity(); // [OOP: Encapsulation] Reads initial stock via getter

            int restockUnits = 5; // Defines restock increment of 5 units
            inventoryService.restockProduct(targetId, restockUnits); // [OOP: Abstraction] Restocks product and logs audit movement

            int updatedStock = productService.getProductById(targetId).getQuantity(); // [OOP: Encapsulation] Reads updated stock via getter
            check(updatedStock == initialStock + restockUnits, // Verifies stock increased by restockUnits
                  "Direct restock increased stock from " + initialStock + " to " + updatedStock); // Assertion message

            List<StockMovement> movements = inventoryService.getMovementsByProductId(targetId); // [OOP: Polymorphism] Fetches audit movements into List<StockMovement>
            check(!movements.isEmpty(), "Stock movement audit record was logged"); // Verifies audit movement exists
            check(movements.get(0).getChangeAmount() == restockUnits && "RESTOCK".equals(movements.get(0).getReason()), // [OOP: Encapsulation] Verifies movement amount and reason via getters
                  "Movement correctly records amount (" + restockUnits + ") and reason (RESTOCK)"); // Assertion message

            // ----------------------------------------------------
            // TEST 3: Stock-Change Request Lifecycle (Staff -> Admin -> Receive)
            // ----------------------------------------------------
            System.out.println("\n--- TEST 3: Stock-Change Request Approval Workflow ---"); // Prints Test 3 header

            // Step 3a: Staff submits request
            session.startSession(staffUser); // [OOP: Encapsulation] Switches session to staffUser
            int requestedQuantity = 8; // Requests 8 additional units
            int requestId = inventoryService.submitStockChangeRequest( // [OOP: Abstraction] Submits stock-change request via InventoryService
                targetId, requestedQuantity, "Need extra inventory for weekend org fair" // Passes target product, quantity, and reason
            );
            check(requestId > 0, "Staff submitted stock change request (ID: " + requestId + ")"); // Verifies generated request ID

            StockChangeRequest req = inventoryService.getAllRequests().stream() // Streams all requests to locate the submitted one
                .filter(r -> r.getRequestId() == requestId) // [OOP: Polymorphism] Filters by requestId using Predicate lambda
                .findFirst().orElse(null); // Returns matching request or null
            check(req != null && req.getStatus() == StockChangeStatus.PENDING, // [OOP: Encapsulation] Verifies status is PENDING via getter
                  "Request status is initially PENDING"); // Assertion message

            // Step 3b: Admin approves request
            session.startSession(adminUser); // [OOP: Encapsulation] Switches session to adminUser
            inventoryService.approveStockChangeRequest(requestId, "Approved by Chairperson"); // [OOP: Abstraction] Approves request via InventoryService

            StockChangeRequest approvedReq = inventoryService.getAllRequests().stream() // Streams requests to reload updated status
                .filter(r -> r.getRequestId() == requestId) // [OOP: Polymorphism] Filters by requestId
                .findFirst().orElse(null); // Returns updated request or null
            check(approvedReq != null && approvedReq.getStatus() == StockChangeStatus.APPROVED, // [OOP: Encapsulation] Verifies status is APPROVED
                  "Admin approved request, status is now APPROVED"); // Assertion message

            // Step 3c: Goods arrive, receive request into stock
            int stockBeforeReceive = productService.getProductById(targetId).getQuantity(); // [OOP: Encapsulation] Reads stock before receiving
            inventoryService.receiveStockChangeRequest(requestId); // [OOP: Abstraction] Marks request RECEIVED and increments stock

            int stockAfterReceive = productService.getProductById(targetId).getQuantity(); // [OOP: Encapsulation] Reads stock after receiving
            check(stockAfterReceive == stockBeforeReceive + requestedQuantity, // Verifies stock increased by requestedQuantity
                  "Receiving request increased stock from " + stockBeforeReceive + " to " + stockAfterReceive); // Assertion message

            StockChangeRequest receivedReq = inventoryService.getAllRequests().stream() // Streams requests to verify RECEIVED status
                .filter(r -> r.getRequestId() == requestId) // [OOP: Polymorphism] Filters by requestId
                .findFirst().orElse(null); // Returns updated request or null
            check(receivedReq != null && receivedReq.getStatus() == StockChangeStatus.RECEIVED, // [OOP: Encapsulation] Verifies status is RECEIVED
                  "Request status is now RECEIVED"); // Assertion message

            List<StockMovement> fulfillMovements = inventoryService.getMovementsByProductId(targetId); // [OOP: Polymorphism] Fetches updated audit movements
            check(fulfillMovements.get(0).getChangeAmount() == requestedQuantity // [OOP: Encapsulation] Verifies movement quantity
                  && "REQUEST_FULFILLED".equals(fulfillMovements.get(0).getReason()), // [OOP: Encapsulation] Verifies movement reason
                  "Movement logged for request fulfillment with reference ID: " + fulfillMovements.get(0).getReferenceId()); // [OOP: Encapsulation] Includes reference ID via getter

            // ----------------------------------------------------
            // TEST 4: Request Cancellation by Requester
            // ----------------------------------------------------
            System.out.println("\n--- TEST 4: Staff Request Cancellation ---"); // Prints Test 4 header
            session.startSession(staffUser); // [OOP: Encapsulation] Switches session to staffUser
            int cancelReqId = inventoryService.submitStockChangeRequest(targetId, 2, "Test cancellation"); // Submits a temporary request to cancel
            inventoryService.cancelStockChangeRequest(cancelReqId); // [OOP: Abstraction] Cancels the pending request

            StockChangeRequest cancelledReq = inventoryService.getAllRequests().stream() // Streams requests to verify CANCELLED status
                .filter(r -> r.getRequestId() == cancelReqId) // [OOP: Polymorphism] Filters by cancelReqId
                .findFirst().orElse(null); // Returns updated request or null
            check(cancelledReq != null && cancelledReq.getStatus() == StockChangeStatus.CANCELLED, // [OOP: Encapsulation] Verifies status is CANCELLED
                  "Requester successfully cancelled their own pending request"); // Assertion message

            // ----------------------------------------------------
            // TEST 5: Dashboard Metrics
            // ----------------------------------------------------
            System.out.println("\n--- TEST 5: Dashboard Aggregations ---"); // Prints Test 5 header
            int totalProducts = inventoryService.getTotalProductCount(); // [OOP: Abstraction] Queries total active product count
            int totalUnits = inventoryService.getTotalStockUnits(); // [OOP: Abstraction] Queries total stock units across catalog
            int lowStockCount = inventoryService.getLowStockCount(); // [OOP: Abstraction] Queries count of low-stock products

            check(totalProducts >= 1, "Dashboard Total Products: " + totalProducts); // Asserts at least 1 product exists
            check(totalUnits >= 1, "Dashboard Total Stock Units: " + totalUnits); // Asserts total stock units is at least 1
            check(lowStockCount >= 0, "Dashboard Low Stock Items Count: " + lowStockCount); // Asserts low-stock count is non-negative

            System.out.println("\n=================================================="); // Prints top success border
            System.out.println(" ALL INVENTORY & SALES TESTS PASSED SUCCESSFULLY!"); // Prints success banner
            System.out.println("=================================================="); // Prints bottom success border

        } catch (Exception e) { // Catches any unexpected test failure
            System.out.println("\nTEST FAILED WITH EXCEPTION:"); // Prints failure header
            e.printStackTrace(); // Prints stack trace
            System.exit(1); // Exits with non-zero status code
        } finally { // Ensures session cleanup always runs
            session.endSession(); // [OOP: Encapsulation] Ends the active user session
        }
    }
}
