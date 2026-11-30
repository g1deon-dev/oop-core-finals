package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.model.SaleItem;
import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.AuthService;
import com.mycompany.oop.core.finals.service.SalesService;
import com.mycompany.oop.core.finals.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Scanner;

/**
 * Purpose: Integration test verifying transactional rollback when attempting a bundle sale with insufficient component stock (sales count and product quantities must remain unchanged).
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Encapsulates raw SQL checks in private static helpers (getStock, getSalesCount, check) and delegates auth/sales logic to AuthService, AuthorizationService, and SalesService.
 * - Encapsulation: Restricts helper methods to private static scope, manages session state via UserSession, and accesses User fields via public getters.
 * - Polymorphism (Interface Reference): Uses List<SaleItem> via List.of(...) when invoking SalesService.recordSale().
 * - Composition / Object Collaboration: Coordinates UserSession, AuthService, AuthorizationService, SalesService, SaleItem, and User.
 */
public class BundleSaleFailureTest { // Test class for verifying rollback on insufficient-stock bundle sales

    private static int getStock(int productId) throws Exception { // [OOP: Encapsulation, Abstraction] Private helper to query current product stock
        String sql = """
            SELECT quantity
            FROM products
            WHERE product_id = ?
            """; // SQL query to retrieve stock quantity for a product ID

        try (Connection conn = DatabaseConnection.getConnection(); // [OOP: Abstraction] Obtains JDBC connection via DatabaseConnection
             PreparedStatement stmt = conn.prepareStatement(sql)) { // Prepares parameterized SQL statement

            stmt.setInt(1, productId); // Binds productId parameter

            try (ResultSet rs = stmt.executeQuery()) { // Executes query and auto-closes ResultSet
                if (!rs.next()) { // Checks if product exists
                    throw new Exception("Product not found: " + productId); // Throws if product ID is not found
                }

                return rs.getInt("quantity"); // Returns current stock quantity
            }
        }
    }

    private static long getSalesCount() throws Exception { // [OOP: Encapsulation, Abstraction] Private helper to count total rows in sales table
        String sql = "SELECT COUNT(*) FROM sales"; // SQL aggregate query to count recorded sales

        try (Connection conn = DatabaseConnection.getConnection(); // [OOP: Abstraction] Obtains JDBC connection
             PreparedStatement stmt = conn.prepareStatement(sql); // Prepares SQL statement
             ResultSet rs = stmt.executeQuery()) { // Executes query and opens ResultSet

            rs.next(); // Advances cursor to the single count row
            return rs.getLong(1); // Returns total sales count
        }
    }

    private static void check(boolean condition, String message) // [OOP: Encapsulation, Abstraction] Private assertion helper
            throws Exception { // Throws Exception if condition is false

        if (!condition) { // Checks whether assertion failed
            throw new Exception("TEST FAILED: " + message); // Throws descriptive test failure
        }
    }

    public static void main(String[] args) { // Program entry point for insufficient-stock bundle sale test

        Scanner scanner = new Scanner(System.in); // Creates Scanner to read chairperson credentials

        UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Creates UserSession to manage active user context
        AuthService authService = new AuthService(session); // [OOP: Abstraction, Composition] Instantiates AuthService with session

        AuthorizationService authorizationService = // [OOP: Abstraction, Composition] Instantiates AuthorizationService for role checks
                new AuthorizationService(session); // Injects UserSession dependency

        SalesService salesService = // [OOP: Abstraction, Composition] Instantiates SalesService for transactional sale operations
                new SalesService(authorizationService, session); // Injects AuthorizationService and UserSession

        try { // Begins try block for test execution
            System.out.println("=== INSUFFICIENT STOCK TEST ==="); // Prints test banner

            System.out.print("Chairperson username: "); // Prompts for chairperson username
            String username = scanner.nextLine(); // Reads username

            System.out.print("Password: "); // Prompts for password
            String password = scanner.nextLine(); // Reads password

            User user = authService.login(username, password); // [OOP: Abstraction] Authenticates user via AuthService

            System.out.println("\nLogin successful!"); // Confirms login succeeded
            System.out.println("Logged in as: " + user.getFullName()); // [OOP: Encapsulation] Prints user's full name via getter

            // Record the database state before the attempt.
            long salesBefore = getSalesCount(); // Captures sales row count before invalid sale attempt
            int shirtBefore = getStock(1); // Captures Org Shirt stock before attempt
            int penBefore = getStock(7); // Captures Org Pen - Blue stock before attempt

            System.out.println("\n=== INVENTORY BEFORE ==="); // Prints pre-attempt database state header
            System.out.println("Recorded sales: " + salesBefore); // Prints initial sales count
            System.out.println("Org Shirt: " + shirtBefore); // Prints initial shirt stock
            System.out.println("Org Pen - Blue: " + penBefore); // Prints initial pen stock

            // One bundle needs 2 shirts and 3 pens.
            // 100 bundles will exceed the available inventory.
            System.out.println("\n=== ATTEMPTING INVALID SALE ==="); // Prints invalid sale attempt header
            System.out.println("Attempting to sell 100 bundles..."); // Logs test action

            boolean rejected = false; // Tracks whether the invalid sale was properly rejected

            try { // Attempts to record an oversized bundle sale expected to fail
                salesService.recordSale( // [OOP: Abstraction] Invokes transactional sale recording
                    List.of( // [OOP: Polymorphism] Passes an immutable List<SaleItem>
                        SaleItem.forBundle(1, "", 0, 100, 0) // [OOP: Abstraction] Uses static factory for 100 units of bundle ID 1
                    )
                );

            } catch (Exception e) { // Catches expected insufficient-stock exception
                rejected = true; // Marks that the sale was rejected as expected
                System.out.println("Sale correctly rejected."); // Logs expected rejection
                System.out.println("Reason: " + e.getMessage()); // Prints rejection reason
            }

            check(rejected, "Insufficient-stock sale was not rejected."); // Asserts that the invalid sale threw an exception

            // Read the database state after the attempt.
            long salesAfter = getSalesCount(); // Captures sales row count after failed attempt
            int shirtAfter = getStock(1); // Captures Org Shirt stock after failed attempt
            int penAfter = getStock(7); // Captures Org Pen - Blue stock after failed attempt

            System.out.println("\n=== INVENTORY AFTER ==="); // Prints post-attempt database state header
            System.out.println("Recorded sales: " + salesAfter); // Prints post-attempt sales count
            System.out.println("Org Shirt: " + shirtAfter); // Prints post-attempt shirt stock
            System.out.println("Org Pen - Blue: " + penAfter); // Prints post-attempt pen stock

            // Verify that nothing changed.
            check( // Asserts no partial sale record was persisted
                salesAfter == salesBefore, // Compares sales count before and after
                "A sale record was created despite insufficient stock." // Failure message
            );

            check( // Asserts Org Shirt stock was not modified
                shirtAfter == shirtBefore, // Compares shirt stock before and after
                "Org Shirt stock changed after the rejected sale." // Failure message
            );

            check( // Asserts Org Pen - Blue stock was not modified
                penAfter == penBefore, // Compares pen stock before and after
                "Org Pen - Blue stock changed after the rejected sale." // Failure message
            );

            authService.logout(); // [OOP: Abstraction] Logs out and clears the session

            System.out.println( // Prints success banner
                "\n=== ALL INSUFFICIENT STOCK TESTS PASSED ===" // Success message
            );

        } catch (Exception e) { // Catches any unexpected test failure
            System.out.println("\nTEST FAILED!"); // Prints failure header
            System.out.println("Reason: " + e.getMessage()); // Prints failure message
            e.printStackTrace(); // Prints stack trace

        } finally { // Ensures Scanner is closed
            scanner.close(); // Closes Scanner resource
        }
    }
}
