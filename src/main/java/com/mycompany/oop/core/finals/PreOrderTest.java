package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.dao.UserDAO;
import com.mycompany.oop.core.finals.model.*;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.BundleService;
import com.mycompany.oop.core.finals.service.PreOrderService;
import com.mycompany.oop.core.finals.service.ProductService;

import java.util.List;

/**
 * Purpose: End-to-end integration test for the PreOrder module covering bundle/product pre-order creation, RBAC enforcement, admin status transitions (PENDING -> READY -> FULFILLED), cancellation, and input validation.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Delegates persistence, authorization, and business rules to UserDAO, ProductService, BundleService, PreOrderService, and AuthorizationService, plus helper check().
 * - Encapsulation: Isolates assertion logic in private static check(), manages active user context in UserSession, and reads model properties via public getters.
 * - Polymorphism (Interface Reference & Lambda): Uses List<Product>, List<Bundle>, List<PreOrder> interfaces and a Predicate lambda in stream().anyMatch().
 * - Composition / Object Collaboration: Orchestrates UserSession, AuthorizationService, ProductService, BundleService, PreOrderService, UserDAO, and domain models.
 */
public class PreOrderTest { // Integration test class for the pre-order workflow and RBAC

    private static void check(boolean condition, String message) { // [OOP: Encapsulation, Abstraction] Private assertion helper for test checks
        if (!condition) { // Checks if assertion condition failed
            throw new RuntimeException("FAILED: " + message); // Throws RuntimeException with failure message
        }
        System.out.println("  [PASS] " + message); // Logs passing assertion message
    }

    public static void main(String[] args) { // Program entry point for pre-order integration tests
        System.out.println("=================================================="); // Prints top banner border
        System.out.println(" PRE-ORDER MODULE INTEGRATION TEST"); // Prints test suite title
        System.out.println("=================================================="); // Prints bottom banner border

        UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Creates UserSession to manage active user context
        AuthorizationService authService = new AuthorizationService(session); // [OOP: Abstraction, Composition] Instantiates AuthorizationService with session
        ProductService productService = new ProductService(authService); // [OOP: Abstraction, Composition] Instantiates ProductService with authService
        BundleService bundleService = new BundleService(authService); // [OOP: Abstraction, Composition] Instantiates BundleService with authService
        PreOrderService preOrderService = new PreOrderService(authService, session); // [OOP: Abstraction, Composition] Instantiates PreOrderService with authService and session

        try { // Begins try block covering all 5 pre-order test scenarios
            // Ensure test users exist
            UserDAO userDAO = new UserDAO(); // [OOP: Abstraction, Composition] Instantiates UserDAO for test user setup
            if (userDAO.findByUsername("admin_test") == null) { // Checks if admin_test user exists
                userDAO.createUser("admin_test", "Admin Tester", "hash", "salt", UserRole.CHAIRPERSON); // Creates CHAIRPERSON test user if missing
            }
            if (userDAO.findByUsername("staff_test") == null) { // Checks if staff_test user exists
                userDAO.createUser("staff_test", "Staff Tester", "hash", "salt", UserRole.COMMITTEE_STAFF); // Creates COMMITTEE_STAFF test user if missing
            }

            User adminUser = userDAO.findByUsername("admin_test"); // Fetches admin_test User entity
            User staffUser = userDAO.findByUsername("staff_test"); // Fetches staff_test User entity

            // Ensure at least one product and one bundle exist
            session.startSession(adminUser); // [OOP: Encapsulation] Starts session as admin to seed fixture data if needed
            List<Product> products = productService.getAllProducts(); // [OOP: Polymorphism] Retrieves all products into a List<Product>
            if (products.isEmpty()) { // Checks if product catalog is empty
                String testProdName = "PreOrder Test Item " + (System.currentTimeMillis() % 100000); // Generates unique test product name
                productService.addProduct(new Product(0, testProdName, 25000, 20, 5, true)); // Inserts a seed Product via ProductService
                products = productService.getAllProducts(); // Reloads product list
            }
            Product testProduct = products.get(0); // Selects the first available Product for testing

            List<Bundle> bundles = bundleService.getAllBundles(); // [OOP: Polymorphism] Retrieves all bundles into a List<Bundle>
            if (bundles.isEmpty()) { // Checks if bundle catalog is empty
                String testBundleName = "PreOrder Test Bundle " + (System.currentTimeMillis() % 100000); // Generates unique test bundle name
                BundleItem item = new BundleItem(testProduct.getProductId(), testProduct.getProductName(), 1); // [OOP: Encapsulation] Creates BundleItem using Product getters
                bundleService.createBundle(new Bundle(testBundleName, 45000, List.of(item))); // [OOP: Composition] Creates seed Bundle composed of the BundleItem
                bundles = bundleService.getAllBundles(); // Reloads bundle list
            }
            Bundle testBundle = bundles.get(0); // Selects the first available Bundle for testing

            // ----------------------------------------------------
            // TEST 1: Staff Creates a Bundle Pre-Order
            // ----------------------------------------------------
            System.out.println("\n--- TEST 1: Staff Creates Bundle Pre-Order ---"); // Prints Test 1 header
            session.startSession(staffUser); // [OOP: Encapsulation] Switches active session to staffUser

            int qty = 2; // Sets bundle pre-order quantity to 2
            long totalCentavos = testBundle.getPriceCentavos() * qty; // [OOP: Encapsulation] Computes total centavos via Bundle getter
            int bundleOrderId = preOrderService.createPreOrder( // [OOP: Abstraction] Creates a bundle pre-order via PreOrderService
                "Juan Dela Cruz", // Customer name
                "09171234567", // Customer contact number
                testBundle.getBundleId(), // [OOP: Encapsulation] Passes bundle ID via getter
                null, // Null productId because this is a bundle pre-order
                qty, // Order quantity
                totalCentavos, // Total amount in centavos
                "Size L, pick up Friday" // Order notes
            );
            check(bundleOrderId > 0, "Staff created bundle pre-order (ID: " + bundleOrderId + ")"); // Verifies generated pre-order ID is positive

            PreOrder fetched = preOrderService.getOrderById(bundleOrderId); // [OOP: Abstraction] Fetches created PreOrder by ID
            check(fetched != null, "Fetched created pre-order by ID"); // Verifies PreOrder was retrieved
            check("Juan Dela Cruz".equals(fetched.getCustomerName()), "Customer name matches"); // [OOP: Encapsulation] Verifies customerName via getter
            check(fetched.getBundleId() != null && fetched.getBundleId() == testBundle.getBundleId(), // [OOP: Encapsulation] Compares bundleId via getters
                  "Bundle ID matches (" + fetched.getBundleId() + ")"); // Assertion message
            check(fetched.getProductId() == null, "Product ID is null for bundle pre-order"); // [OOP: Encapsulation] Verifies productId is null
            check(fetched.getStatus() == PreOrderStatus.PENDING, "Initial status is PENDING"); // [OOP: Encapsulation] Verifies initial status is PENDING
            check(fetched.getTotalCentavos() == totalCentavos, // [OOP: Encapsulation] Verifies totalCentavos via getter
                  "Total centavos matches (" + fetched.getFormattedTotal() + ")"); // [OOP: Encapsulation] Formats total via model helper

            // ----------------------------------------------------
            // TEST 2: Role-Based Access Control
            // ----------------------------------------------------
            System.out.println("\n--- TEST 2: Staff Blocked from Admin Status Transitions ---"); // Prints Test 2 header
            boolean blockedMarkReady = false; // Tracks whether staff is blocked from markReady()
            try { // Attempts admin-only markReady() while logged in as staff
                preOrderService.markReady(bundleOrderId); // Expected to throw SecurityException
            } catch (SecurityException se) { // Catches expected SecurityException
                blockedMarkReady = true; // Confirms RBAC blocked staff
            }
            check(blockedMarkReady, "Staff is blocked from markReady() (SecurityException)"); // Asserts markReady() was blocked

            boolean blockedFulfill = false; // Tracks whether staff is blocked from fulfillOrder()
            try { // Attempts admin-only fulfillOrder() while logged in as staff
                preOrderService.fulfillOrder(bundleOrderId); // Expected to throw SecurityException
            } catch (SecurityException se) { // Catches expected SecurityException
                blockedFulfill = true; // Confirms RBAC blocked staff
            }
            check(blockedFulfill, "Staff is blocked from fulfillOrder() (SecurityException)"); // Asserts fulfillOrder() was blocked

            // ----------------------------------------------------
            // TEST 3: Admin Workflow (PENDING -> READY -> FULFILLED)
            // ----------------------------------------------------
            System.out.println("\n--- TEST 3: Admin Workflow (PENDING -> READY -> FULFILLED) ---"); // Prints Test 3 header
            session.startSession(adminUser); // [OOP: Encapsulation] Switches active session to adminUser

            preOrderService.markReady(bundleOrderId); // [OOP: Abstraction] Transitions order from PENDING to READY
            PreOrder readyOrder = preOrderService.getOrderById(bundleOrderId); // Reloads order from database
            check(readyOrder.getStatus() == PreOrderStatus.READY, "Admin marked order as READY"); // [OOP: Encapsulation] Verifies READY status

            List<PreOrder> readyList = preOrderService.getReadyOrders(); // [OOP: Polymorphism] Fetches all READY orders into List<PreOrder>
            check(readyList.stream().anyMatch(o -> o.getOrderId() == bundleOrderId), // [OOP: Polymorphism] Uses Predicate lambda to locate order ID
                  "Order appears in getReadyOrders()"); // Assertion message

            preOrderService.fulfillOrder(bundleOrderId); // [OOP: Abstraction] Transitions order from READY to FULFILLED
            PreOrder fulfilledOrder = preOrderService.getOrderById(bundleOrderId); // Reloads order from database
            check(fulfilledOrder.getStatus() == PreOrderStatus.FULFILLED, "Admin marked order as FULFILLED"); // [OOP: Encapsulation] Verifies FULFILLED status

            // ----------------------------------------------------
            // TEST 4: Product Pre-Order & Staff Self-Cancellation
            // ----------------------------------------------------
            System.out.println("\n--- TEST 4: Product Pre-Order & Staff Cancellation ---"); // Prints Test 4 header
            session.startSession(staffUser); // [OOP: Encapsulation] Switches active session back to staffUser

            int prodOrderId = preOrderService.createPreOrder( // [OOP: Abstraction] Creates a single-product pre-order
                "Maria Santos", // Customer name
                "09189876543", // Customer contact number
                null, // Null bundleId because this is a product pre-order
                testProduct.getProductId(), // [OOP: Encapsulation] Passes product ID via getter
                1, // Quantity 1
                testProduct.getPriceCentavos(), // [OOP: Encapsulation] Passes product price via getter
                "From Google Form row 12" // Order notes
            );
            check(prodOrderId > 0, "Staff created product pre-order (ID: " + prodOrderId + ")"); // Verifies generated order ID

            PreOrder prodOrder = preOrderService.getOrderById(prodOrderId); // Fetches product pre-order
            check(prodOrder.getBundleId() == null && prodOrder.getProductId() != null, // [OOP: Encapsulation] Verifies productId is set and bundleId is null
                  "Bundle ID is null and Product ID is set (" + prodOrder.getProductId() + ")"); // Assertion message

            preOrderService.cancelOrder(prodOrderId); // [OOP: Abstraction] Staff cancels their own PENDING pre-order
            PreOrder cancelledOrder = preOrderService.getOrderById(prodOrderId); // Reloads cancelled order
            check(cancelledOrder.getStatus() == PreOrderStatus.CANCELLED, // [OOP: Encapsulation] Verifies CANCELLED status
                  "Staff cancelled their own PENDING pre-order"); // Assertion message

            // Verify fulfilled order cannot be cancelled even by Admin
            session.startSession(adminUser); // [OOP: Encapsulation] Switches active session to adminUser
            boolean blockedCancelFulfilled = false; // Tracks whether cancelling a FULFILLED order is blocked
            try { // Attempts to cancel an already fulfilled order
                preOrderService.cancelOrder(bundleOrderId); // Expected to throw IllegalStateException
            } catch (IllegalStateException ise) { // Catches expected IllegalStateException
                blockedCancelFulfilled = true; // Confirms state guard prevented cancellation
            }
            check(blockedCancelFulfilled, "Cannot cancel an already FULFILLED order (IllegalStateException)"); // Asserts cancellation was blocked

            // ----------------------------------------------------
            // TEST 5: Input Validation
            // ----------------------------------------------------
            System.out.println("\n--- TEST 5: Input Validation ---"); // Prints Test 5 header
            boolean rejectedBlankName = false; // Tracks whether blank customer name is rejected
            try { // Attempts to create a pre-order with whitespace-only customer name
                preOrderService.createPreOrder("  ", "", testBundle.getBundleId(), null, 1, 1000, ""); // Expected to throw IllegalArgumentException
            } catch (IllegalArgumentException iae) { // Catches expected IllegalArgumentException
                rejectedBlankName = true; // Confirms validation rejected blank name
            }
            check(rejectedBlankName, "Blank customer name rejected"); // Asserts blank customer name was rejected

            boolean rejectedBothIds = false; // Tracks whether passing both bundleId and productId is rejected
            try { // Attempts to create a pre-order specifying both bundleId and productId
                preOrderService.createPreOrder("Test", "", testBundle.getBundleId(), testProduct.getProductId(), 1, 1000, ""); // Expected to throw IllegalArgumentException
            } catch (IllegalArgumentException iae) { // Catches expected IllegalArgumentException
                rejectedBothIds = true; // Confirms mutual-exclusion validation
            }
            check(rejectedBothIds, "Passing both bundleId and productId rejected"); // Asserts both-IDs input was rejected

            System.out.println("\n=================================================="); // Prints top success border
            System.out.println(" ALL PRE-ORDER TESTS PASSED SUCCESSFULLY!"); // Prints success banner
            System.out.println("=================================================="); // Prints bottom success border

        } catch (Exception e) { // Catches any unexpected test failure
            System.out.println("\nTEST FAILED WITH EXCEPTION:"); // Prints failure header
            e.printStackTrace(); // Prints stack trace
            System.exit(1); // Exits with non-zero status code
        } finally { // Ensures session is always terminated
            session.endSession(); // [OOP: Encapsulation] Ends the active user session
        }
    }
}
