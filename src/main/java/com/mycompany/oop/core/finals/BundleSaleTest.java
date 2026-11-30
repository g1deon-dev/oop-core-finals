package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.model.Sale;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Purpose: End-to-end integration test that verifies recording a bundle sale, persisting the Sale and SaleItem records, snapshotting bundle component deductions, and deducting component product stock.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Hides JDBC connection pooling, auth, and transactional sale processing behind DatabaseConnection, AuthService, AuthorizationService, and SalesService, plus private helper methods getStock() and check().
 * - Encapsulation: Isolates helper methods as private static, manages user state in UserSession, and reads Sale, SaleItem, and User fields via public getters.
 * - Polymorphism (Interface Reference): Uses Map<Integer, Integer> backed by HashMap and List<SaleItem> interfaces.
 * - Composition / Object Collaboration: Coordinates UserSession, AuthService, AuthorizationService, SalesService, Sale, SaleItem, and User objects.
 */
public class BundleSaleTest { // Integration test class for verifying bundle sales and component stock deductions

    private static int getStock(int productId) throws Exception { // [OOP: Encapsulation, Abstraction] Private helper querying current stock quantity for a product
        String sql = """
            SELECT quantity
            FROM products
            WHERE product_id = ?
            """; // SQL query to fetch product stock quantity by ID

        try (Connection conn = DatabaseConnection.getConnection(); // [OOP: Abstraction] Obtains a JDBC connection via DatabaseConnection
             PreparedStatement stmt = conn.prepareStatement(sql)) { // Prepares parameterized SQL statement with try-with-resources

            stmt.setInt(1, productId); // Binds productId to the SQL query parameter

            try (ResultSet rs = stmt.executeQuery()) { // Executes query and auto-closes ResultSet
                if (!rs.next()) { // Checks if a matching product row exists
                    throw new Exception( // Throws exception when product ID is missing
                        "Product not found: " + productId // Includes missing product ID in message
                    );
                }

                return rs.getInt("quantity"); // Returns the current quantity column value
            }
        }
    }

    private static void check(boolean condition, String message) // [OOP: Encapsulation, Abstraction] Private assertion helper for validating test conditions
            throws Exception { // Declares checked Exception on assertion failure

        if (!condition) { // Evaluates whether the test condition failed
            throw new Exception("TEST FAILED: " + message); // Throws descriptive failure exception
        }
    }

    public static void main(String[] args) { // Program entry point for bundle sale integration test

        Scanner scanner = new Scanner(System.in); // Creates Scanner for reading chairperson credentials

        UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Creates UserSession to store active user state
        AuthService authService = new AuthService(session); // [OOP: Abstraction, Composition] Instantiates AuthService bound to session

        AuthorizationService authorizationService = // [OOP: Abstraction, Composition] Instantiates AuthorizationService for role validation
                new AuthorizationService(session); // Injects UserSession dependency

        SalesService salesService = // [OOP: Abstraction, Composition] Instantiates SalesService for recording and retrieving sales
                new SalesService(authorizationService, session); // Injects AuthorizationService and UserSession

        try { // Begins try block for authentication, precondition checks, sale recording, and verification
            System.out.println("=== BUNDLE SALES TEST ==="); // Prints test suite banner

            System.out.print("Chairperson username: "); // Prompts for chairperson username
            String username = scanner.nextLine(); // Reads username input

            System.out.print("Password: "); // Prompts for password
            String password = scanner.nextLine(); // Reads password input

            User user = authService.login(username, password); // [OOP: Abstraction] Authenticates user via AuthService

            System.out.println("\nLogin successful!"); // Confirms login succeeded
            System.out.println("Logged in as: " + user.getFullName()); // [OOP: Encapsulation] Prints full name via getter
            System.out.println("Role: " + user.getRole()); // [OOP: Encapsulation] Prints role via getter

            // Verify the expected bundle before making a sale.
            System.out.println("\n=== CHECKING PRECONDITIONS ==="); // Prints precondition check header

            String bundleSql = """
                SELECT bundle_name, price_centavos, is_active
                FROM bundles
                WHERE bundle_id = 1
                """; // SQL query to inspect bundle ID 1 metadata

            try (Connection conn = DatabaseConnection.getConnection(); // [OOP: Abstraction] Acquires database connection
                 PreparedStatement stmt = // Prepares the bundle lookup statement
                         conn.prepareStatement(bundleSql); // Compiles bundleSql
                 ResultSet rs = stmt.executeQuery()) { // Executes query and manages ResultSet lifecycle

                check(rs.next(), "Bundle ID 1 does not exist."); // Asserts that bundle ID 1 exists

                check( // Asserts that bundle name matches expected test fixture
                    rs.getString("bundle_name").equals( // Reads bundle_name column
                        "Test Organization Package" // Expected bundle name
                    ),
                    "Unexpected bundle name." // Failure message if name differs
                );

                check( // Asserts that bundle price matches ₱550.00 (55000 centavos)
                    rs.getLong("price_centavos") == 55000, // Compares stored centavos
                    "Unexpected bundle price." // Failure message if price differs
                );

                check( // Asserts that bundle is active
                    rs.getBoolean("is_active"), // Reads is_active flag
                    "Bundle is inactive." // Failure message if bundle is inactive
                );
            }

            // Verify the bundle's exact components.
            Map<Integer, Integer> expectedComponents = // [OOP: Polymorphism] Uses Map interface backed by HashMap for expected bundle items
                    new HashMap<>(); // Instantiates HashMap for expected productId -> quantity mapping

            expectedComponents.put(1, 2); // Expects 2 units of product ID 1 per bundle
            expectedComponents.put(7, 3); // Expects 3 units of product ID 7 per bundle

            Map<Integer, Integer> actualComponents = // [OOP: Polymorphism] Uses Map interface backed by HashMap for actual bundle items
                    new HashMap<>(); // Instantiates HashMap to hold queried components

            String componentsSql = """
                SELECT product_id, quantity
                FROM bundle_items
                WHERE bundle_id = 1
                """; // SQL query to fetch component products and quantities for bundle ID 1

            try (Connection conn = DatabaseConnection.getConnection(); // [OOP: Abstraction] Acquires JDBC connection
                 PreparedStatement stmt = // Prepares component query
                         conn.prepareStatement(componentsSql); // Compiles componentsSql
                 ResultSet rs = stmt.executeQuery()) { // Executes query and opens ResultSet

                while (rs.next()) { // Iterates over all component rows for bundle 1
                    actualComponents.put( // Stores product ID and quantity into actualComponents map
                        rs.getInt("product_id"), // Reads component product_id
                        rs.getInt("quantity") // Reads component quantity per bundle
                    );
                }
            }

            check( // Asserts actual bundle components match expected components
                actualComponents.equals(expectedComponents), // Compares maps for equality
                "Bundle components do not match the expected setup." // Failure message
            );

            int shirtBefore = getStock(1); // Queries Org Shirt stock before sale
            int penBefore = getStock(7); // Queries Org Pen - Blue stock before sale

            check(shirtBefore >= 2, "Insufficient Org Shirt stock."); // Ensures enough shirts exist for 1 bundle
            check(penBefore >= 3, "Insufficient Org Pen - Blue stock."); // Ensures enough pens exist for 1 bundle

            System.out.println("Bundle: Test Organization Package"); // Prints bundle name
            System.out.println("Price: ₱550.00"); // Prints bundle price
            System.out.println("Org Shirt stock before: " + shirtBefore); // Prints initial shirt stock
            System.out.println("Org Pen - Blue stock before: " + penBefore); // Prints initial pen stock

            // Record exactly one bundle sale.
            System.out.println("\n=== RECORDING BUNDLE SALE ==="); // Prints sale recording section header

            List<SaleItem> items = List.of( // [OOP: Polymorphism] Creates an immutable List<SaleItem> containing one bundle item
                SaleItem.forBundle(1, "", 0, 1, 0) // [OOP: Abstraction] Uses static factory method forBundle() to construct a bundle SaleItem
            );

            long saleId = salesService.recordSale(items); // [OOP: Abstraction] Records the bundle sale and returns generated sale ID

            System.out.println("Sale recorded. Sale ID: " + saleId); // Displays generated sale ID

            // Retrieve and verify the sale.
            System.out.println("\n=== VERIFYING SALE RECORD ==="); // Prints sale verification section header

            Sale sale = salesService.getSaleById(saleId); // [OOP: Abstraction] Retrieves persisted Sale record by ID

            check(sale != null, "Sale could not be retrieved."); // Verifies Sale was returned
            check( // Verifies sale total equals 55000 centavos
                sale.getTotalCentavos() == 55000, // [OOP: Encapsulation] Reads total via Sale getter
                "Incorrect sale total." // Failure message
            );
            check( // Verifies sale contains exactly one line item
                sale.getItems().size() == 1, // [OOP: Encapsulation] Reads items list size via Sale getter
                "Expected exactly one sale item." // Failure message
            );

            SaleItem soldItem = sale.getItems().get(0); // [OOP: Encapsulation] Retrieves the single SaleItem from Sale

            check(soldItem.isBundle(), "Sale item is not marked as a bundle."); // [OOP: Encapsulation] Checks bundle flag via getter
            check( // Verifies bundle ID equals 1
                soldItem.getBundleId() == 1, // [OOP: Encapsulation] Reads bundleId via getter
                "Incorrect bundle ID in sale item." // Failure message
            );
            check( // Verifies product ID is 0 for bundle line items
                soldItem.getProductId() == 0, // [OOP: Encapsulation] Reads productId via getter
                "Bundle sale item unexpectedly has a product ID." // Failure message
            );
            check( // Verifies bundle name on the sale item
                soldItem.getProductName().equals( // [OOP: Encapsulation] Reads productName via getter
                    "Test Organization Package" // Expected bundle name
                ),
                "Incorrect bundle name in sale item." // Failure message
            );
            check( // Verifies unit price equals 55000 centavos
                soldItem.getUnitPriceCentavos() == 55000, // [OOP: Encapsulation] Reads unitPriceCentavos via getter
                "Incorrect bundle unit price." // Failure message
            );
            check( // Verifies sold bundle quantity equals 1
                soldItem.getQuantity() == 1, // [OOP: Encapsulation] Reads quantity via getter
                "Incorrect bundle quantity." // Failure message
            );
            check( // Verifies subtotal equals 55000 centavos
                soldItem.getSubtotalCentavos() == 55000, // [OOP: Encapsulation] Reads subtotalCentavos via getter
                "Incorrect bundle subtotal." // Failure message
            );

            System.out.println("Sale total: ₱" // Prints formatted sale total
                    + sale.getTotalCentavos() / 100.0); // [OOP: Encapsulation] Converts centavos to pesos
            System.out.println("Sale item: " + soldItem.getProductName()); // [OOP: Encapsulation] Prints sold bundle name
            System.out.println("Bundle ID: " + soldItem.getBundleId()); // [OOP: Encapsulation] Prints sold bundle ID

            // Verify the historical component snapshot.
            System.out.println("\n=== VERIFYING COMPONENT SNAPSHOT ==="); // Prints snapshot verification header

            Map<Integer, Integer> expectedDeductions = // [OOP: Polymorphism] Uses Map interface for expected component deductions
                    new HashMap<>(); // Instantiates HashMap

            expectedDeductions.put(1, 2); // Expects 2 Org Shirts deducted
            expectedDeductions.put(7, 3); // Expects 3 Org Pens deducted

            Map<Integer, Integer> actualDeductions = // [OOP: Polymorphism] Uses Map interface for actual snapshot deductions
                    new HashMap<>(); // Instantiates HashMap

            String snapshotSql = """
                SELECT product_id, product_name,
                       quantity_per_bundle, total_quantity_deducted
                FROM sale_bundle_components
                WHERE sale_item_id = ?
                """; // SQL query to inspect historical bundle component snapshot rows

            try (Connection conn = DatabaseConnection.getConnection(); // [OOP: Abstraction] Acquires JDBC connection
                 PreparedStatement stmt = // Prepares snapshot query
                         conn.prepareStatement(snapshotSql)) { // Compiles snapshotSql

                stmt.setLong(1, soldItem.getSaleItemId()); // [OOP: Encapsulation] Binds saleItemId via getter

                try (ResultSet rs = stmt.executeQuery()) { // Executes snapshot query
                    while (rs.next()) { // Iterates through each snapshotted component

                        int productId = rs.getInt("product_id"); // Reads component product ID
                        int quantityPerBundle = // Reads quantity per bundle
                                rs.getInt("quantity_per_bundle"); // Fetches quantity_per_bundle column
                        int totalDeducted = // Reads total deducted quantity
                                rs.getInt("total_quantity_deducted"); // Fetches total_quantity_deducted column

                        check( // For 1 bundle sold, per-bundle quantity must equal total deducted
                            quantityPerBundle == totalDeducted, // Compares per-bundle and total deducted values
                            "Incorrect component deduction for product " // Error prefix
                                    + productId // Appends product ID
                        );

                        actualDeductions.put( // Records actual deduction for this product
                            productId, totalDeducted // Maps productId to totalDeducted
                        );

                        System.out.println( // Prints component snapshot details
                            rs.getString("product_name") // Reads snapshotted product name
                            + " | Per bundle: " + quantityPerBundle // Prints per-bundle count
                            + " | Deducted: " + totalDeducted // Prints total deducted count
                        );
                    }
                }
            }

            check( // Asserts snapshot deductions match expected deductions
                actualDeductions.equals(expectedDeductions), // Compares actual vs expected maps
                "Component snapshot does not match expected deductions." // Failure message
            );

            // Verify inventory deductions.
            System.out.println("\n=== VERIFYING INVENTORY ==="); // Prints inventory verification header

            int shirtAfter = getStock(1); // Queries Org Shirt stock after sale
            int penAfter = getStock(7); // Queries Org Pen - Blue stock after sale

            check( // Verifies Org Shirt stock decreased by 2
                shirtAfter == shirtBefore - 2, // Compares post-sale stock to expected value
                "Org Shirt stock was not deducted correctly." // Failure message
            );

            check( // Verifies Org Pen - Blue stock decreased by 3
                penAfter == penBefore - 3, // Compares post-sale stock to expected value
                "Org Pen - Blue stock was not deducted correctly." // Failure message
            );

            System.out.println( // Prints Org Shirt stock transition
                "Org Shirt: " + shirtBefore + " -> " + shirtAfter // Formats before -> after stock
            );

            System.out.println( // Prints Org Pen - Blue stock transition
                "Org Pen - Blue: " + penBefore + " -> " + penAfter // Formats before -> after stock
            );

            authService.logout(); // [OOP: Abstraction] Logs out and clears the active session

            System.out.println("\n=== ALL BUNDLE SALE TESTS PASSED ==="); // Prints success banner

        } catch (Exception e) { // Catches any test assertion or runtime failure
            System.out.println("\nTEST FAILED!"); // Prints failure header
            System.out.println("Reason: " + e.getMessage()); // Prints failure reason
            e.printStackTrace(); // Prints stack trace

        } finally { // Ensures Scanner is closed
            scanner.close(); // Closes Scanner resource
        }
    }
}
