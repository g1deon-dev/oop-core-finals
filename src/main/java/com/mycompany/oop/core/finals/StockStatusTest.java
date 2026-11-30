package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.model.*;
import com.mycompany.oop.core.finals.security.*;
import com.mycompany.oop.core.finals.service.*;

import java.util.List;

/**
 * Purpose: Console integration test that verifies filtering products by StockStatus (IN_STOCK, LOW_STOCK, OUT_OF_STOCK) through ProductService.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Delegates authorization and stock-status filtering to ProductService and AuthorizationService, and isolates test execution in testStatus().
 * - Encapsulation: Manages user state via UserSession and accesses Product fields exclusively through public getters.
 * - Polymorphism (Interface Reference): Stores query results in a List<Product> interface reference.
 * - Composition / Object Collaboration: Composes UserSession, AuthorizationService, and ProductService to execute authorized service calls.
 */
public class StockStatusTest { // Test class for verifying stock status filtering in ProductService

    public static void main(String[] args) { // Program entry point for running stock status tests
        UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Creates a session object to hold the active user

        session.startSession(new User( // [OOP: Encapsulation] Starts a session with a newly constructed CHAIRPERSON User
            0, // Placeholder user ID
            "sorting_test", // Test username
            "Sorting Test", // Test display name
            UserRole.CHAIRPERSON, // Assigns CHAIRPERSON role for authorization
            true // Marks test user as active
        ));

        ProductService productService = // [OOP: Abstraction, Composition] Instantiates ProductService composed with AuthorizationService
            new ProductService(new AuthorizationService(session)); // Injects AuthorizationService bound to the active session

        try { // Begins try block for executing stock status checks
            System.out.println("=== STOCK STATUS TEST ==="); // Prints test suite banner

            testStatus(productService, StockStatus.IN_STOCK); // Tests retrieval of IN_STOCK products
            testStatus(productService, StockStatus.LOW_STOCK); // Tests retrieval of LOW_STOCK products
            testStatus(productService, StockStatus.OUT_OF_STOCK); // Tests retrieval of OUT_OF_STOCK products

            System.out.println("\nALL STOCK STATUS TESTS COMPLETED."); // Prints test completion message

        } catch (Exception e) { // Catches any exception thrown during service calls
            System.out.println("\nTEST FAILED: " + e.getMessage()); // Prints failure message
            e.printStackTrace(); // Prints stack trace for debugging
            System.exit(1); // Exits with error status code 1
        } finally { // Ensures session cleanup executes regardless of outcome
            session.endSession(); // [OOP: Encapsulation] Ends the user session
        }
    }

    private static void testStatus( // [OOP: Encapsulation, Abstraction] Private helper method encapsulating a single StockStatus test
            ProductService service, // Service instance used to query products by stock status
            StockStatus status) throws Exception { // StockStatus enum value to filter by

        System.out.println("\n--- " + status + " ---"); // Prints section header for the tested stock status

        List<Product> products = // [OOP: Polymorphism] Uses the List interface to reference the returned products
            service.getProductsByStockStatus(status); // Queries ProductService for products matching the given status

        for (Product product : products) { // Loops through each matching Product
            System.out.printf( // Prints formatted product inventory details
                "ID: %d | Name: %s | Quantity: %d | Threshold: %d%n", // Format string for product details
                product.getProductId(), // [OOP: Encapsulation] Retrieves product ID via getter
                product.getProductName(), // [OOP: Encapsulation] Retrieves product name via getter
                product.getQuantity(), // [OOP: Encapsulation] Retrieves current quantity via getter
                product.getLowStockThreshold() // [OOP: Encapsulation] Retrieves low-stock threshold via getter
            );
        }

        System.out.println("Products found: " + products.size()); // Displays count of products matching the status
    }
}
