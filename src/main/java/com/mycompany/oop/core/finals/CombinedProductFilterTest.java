package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.model.*;
import com.mycompany.oop.core.finals.security.*;
import com.mycompany.oop.core.finals.service.*;

import java.util.List;

/**
 * Purpose: Integration test that verifies combined stock-status filtering and multi-field sorting in ProductService, asserting both filter accuracy and sort order.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Hides database queries and authorization checks behind ProductService and AuthorizationService, and abstracts verification logic into testCombination().
 * - Encapsulation: Uses UserSession to manage active user state and accesses Product fields via public getters.
 * - Polymorphism (Interface Reference): Stores query results using the List<Product> interface.
 * - Composition / Object Collaboration: Composes UserSession, AuthorizationService, and ProductService, and collaborates with Product and enum types.
 */
public class CombinedProductFilterTest { // Test class for combined stock status filtering and sorting

    public static void main(String[] args) { // Program entry point for running combined filter/sort tests
        UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Instantiates UserSession to track the active user

        session.startSession(new User( // [OOP: Encapsulation] Starts a session with a test CHAIRPERSON User object
            0, // Placeholder user ID
            "combined_test", // Test username
            "Combined Test", // Test display name
            UserRole.CHAIRPERSON, // Grants CHAIRPERSON privileges
            true // Marks user account as active
        ));

        ProductService service = // [OOP: Abstraction, Composition] Creates ProductService with an AuthorizationService dependency
            new ProductService(new AuthorizationService(session)); // Injects AuthorizationService bound to the session

        try { // Begins try block to catch test or assertion failures
            System.out.println("=== COMBINED FILTER AND SORT TEST ==="); // Prints test suite header

            testCombination( // Tests LOW_STOCK filter sorted by QUANTITY ascending
                service, // ProductService instance under test
                StockStatus.LOW_STOCK, // Filter by LOW_STOCK status
                ProductSortField.QUANTITY, // Sort by quantity field
                SortDirection.ASCENDING // Sort in ascending order
            );

            testCombination( // Tests IN_STOCK filter sorted by PRICE descending
                service, // ProductService instance under test
                StockStatus.IN_STOCK, // Filter by IN_STOCK status
                ProductSortField.PRICE, // Sort by price field
                SortDirection.DESCENDING // Sort in descending order
            );

            testCombination( // Tests OUT_OF_STOCK filter sorted by NAME ascending
                service, // ProductService instance under test
                StockStatus.OUT_OF_STOCK, // Filter by OUT_OF_STOCK status
                ProductSortField.NAME, // Sort by product name
                SortDirection.ASCENDING // Sort in ascending order
            );

            System.out.println("\nALL COMBINED TESTS PASSED."); // Prints success banner if all combinations pass

        } catch (Exception e) { // Catches any unexpected exceptions during test execution
            System.out.println("\nTEST FAILED: " + e.getMessage()); // Logs failure message
            e.printStackTrace(); // Prints stack trace for debugging
            System.exit(1); // Exits with non-zero status code on failure
        } finally { // Guarantees session cleanup executes
            session.endSession(); // [OOP: Encapsulation] Terminates the active user session
        }
    }

    private static void testCombination( // [OOP: Encapsulation, Abstraction] Private helper encapsulating filter + sort verification
            ProductService service, // Service used to fetch filtered and sorted products
            StockStatus status, // Expected StockStatus filter
            ProductSortField field, // Field used for sorting
            SortDirection direction) throws Exception { // Sort direction (ascending/descending)

        System.out.println("\n--- " + status + " | " // Prints header for the current test combination
            + field + " | " + direction + " ---"); // Appends sort field and direction to header

        List<Product> products = // [OOP: Polymorphism] References the returned collection via the List interface
            service.getProductsByStockStatusSorted( // Calls service method combining filter and sort
                status, field, direction // Passes filter status, sort field, and sort direction
            );

        for (Product product : products) { // Iterates through each returned Product to validate its stock status
            int quantity = product.getQuantity(); // [OOP: Encapsulation] Reads current stock quantity via getter
            int threshold = product.getLowStockThreshold(); // [OOP: Encapsulation] Reads low-stock threshold via getter

            boolean validStatus = switch (status) { // Evaluates whether the product matches the expected StockStatus
                case IN_STOCK -> quantity > threshold; // IN_STOCK requires quantity strictly above threshold
                case LOW_STOCK -> // LOW_STOCK requires quantity between 1 and threshold inclusive
                    quantity > 0 && quantity <= threshold; // Checks positive quantity at or below threshold
                case OUT_OF_STOCK -> quantity == 0; // OUT_OF_STOCK requires quantity to be zero
            };

            if (!validStatus) { // Checks if the product violated the stock status filter
                throw new AssertionError( // Throws AssertionError on filter mismatch
                    "Incorrect stock status for: " // Error prefix
                    + product.getProductName() // [OOP: Encapsulation] Includes offending product name via getter
                );
            }

            System.out.printf( // Prints details of the validated product
                "ID: %d | Name: %s | Quantity: %d | Price: %d%n", // Output format string
                product.getProductId(), // [OOP: Encapsulation] Gets product ID
                product.getProductName(), // [OOP: Encapsulation] Gets product name
                quantity, // Prints product quantity
                product.getPriceCentavos() // [OOP: Encapsulation] Gets price in centavos
            );
        }

        for (int i = 1; i < products.size(); i++) { // Verifies pairwise sort order across the returned list
            Product previous = products.get(i - 1); // Retrieves the preceding Product in the list
            Product current = products.get(i); // Retrieves the current Product in the list

            int comparison = switch (field) { // Computes comparison result based on the active sort field
                case ID -> Integer.compare( // Compares product IDs numerically
                    previous.getProductId(), current.getProductId() // [OOP: Encapsulation] Compares IDs via getters
                );
                case NAME -> previous.getProductName().compareToIgnoreCase( // Compares product names case-insensitively
                    current.getProductName() // [OOP: Encapsulation] Reads current product name via getter
                );
                case QUANTITY -> Integer.compare( // Compares stock quantities numerically
                    previous.getQuantity(), current.getQuantity() // [OOP: Encapsulation] Compares quantities via getters
                );
                case PRICE -> Integer.compare( // Compares prices in centavos numerically
                    previous.getPriceCentavos(), current.getPriceCentavos() // [OOP: Encapsulation] Compares prices via getters
                );
            };

            if (direction == SortDirection.DESCENDING) { // Checks if sorting is descending
                comparison = -comparison; // Inverts comparison sign for descending order validation
            }

            if (comparison > 0) { // Checks if previous element should have come after current element
                throw new AssertionError("Incorrect sorting order."); // Fails test if sort order is violated
            }
        }

        System.out.println("Products found: " + products.size()); // Prints total matching products count
        System.out.println("Status and sorting: PASSED"); // Confirms both status filter and sort order passed
    }
}
