package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.model.*;
import com.mycompany.oop.core.finals.security.*;
import com.mycompany.oop.core.finals.service.*;

import java.util.List;

/**
 * Purpose: Integration test that verifies keyword search combined with stock-status filtering and sorting in ProductService.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Delegates search, filtering, sorting, and authorization to ProductService and AuthorizationService, and encapsulates test assertions in testSearch().
 * - Encapsulation: Manages active user context via UserSession and reads Product properties exclusively through public getters.
 * - Polymorphism (Interface Reference): Uses the List<Product> interface to hold service results.
 * - Composition / Object Collaboration: Composes UserSession, AuthorizationService, and ProductService to test product search workflows.
 */
public class ProductSearchFilterSortTest { // Test class for combined product search, filter, and sort

    public static void main(String[] args) { // Program entry point for executing search/filter/sort tests
        UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Creates a UserSession to hold the test user context

        session.startSession(new User( // [OOP: Encapsulation] Starts a session with an active CHAIRPERSON User
            0, // Placeholder user ID
            "search_test", // Test username
            "Search Test", // Test display name
            UserRole.CHAIRPERSON, // Assigns CHAIRPERSON role
            true // Marks user as active
        ));

        ProductService service = // [OOP: Abstraction, Composition] Instantiates ProductService with AuthorizationService
            new ProductService(new AuthorizationService(session)); // Injects AuthorizationService bound to the session

        try { // Begins try block for test execution
            System.out.println("=== SEARCH + FILTER + SORT TEST ==="); // Prints test suite header

            testSearch( // Tests keyword "Org" with LOW_STOCK filter sorted by QUANTITY ascending
                service, "Org", // Service instance and search keyword
                StockStatus.LOW_STOCK, // Stock status filter
                ProductSortField.QUANTITY, // Sort field
                SortDirection.ASCENDING // Sort direction
            );

            testSearch( // Tests keyword "Org" with IN_STOCK filter sorted by PRICE descending
                service, "Org", // Service instance and search keyword
                StockStatus.IN_STOCK, // Stock status filter
                ProductSortField.PRICE, // Sort field
                SortDirection.DESCENDING // Sort direction
            );

            testSearch( // Tests keyword "Org" with OUT_OF_STOCK filter sorted by NAME ascending
                service, "Org", // Service instance and search keyword
                StockStatus.OUT_OF_STOCK, // Stock status filter
                ProductSortField.NAME, // Sort field
                SortDirection.ASCENDING // Sort direction
            );

            testSearch( // Tests non-matching keyword to verify empty result handling
                service, "NoSuchProduct", // Service instance and non-existent keyword
                StockStatus.IN_STOCK, // Stock status filter
                ProductSortField.NAME, // Sort field
                SortDirection.ASCENDING // Sort direction
            );

            System.out.println("\nALL SEARCH, FILTER, AND SORT TESTS PASSED."); // Prints overall success message

        } catch (Exception e) { // Catches any runtime or SQL exceptions
            System.out.println("\nTEST FAILED: " + e.getMessage()); // Logs failure reason
            e.printStackTrace(); // Prints stack trace for debugging
            System.exit(1); // Exits with error status 1
        } finally { // Ensures session cleanup runs
            session.endSession(); // [OOP: Encapsulation] Ends the user session
        }
    }

    private static void testSearch( // [OOP: Encapsulation, Abstraction] Private helper method encapsulating search, filter, and sort assertions
            ProductService service, // ProductService under test
            String keyword, // Search keyword to match against product names
            StockStatus status, // StockStatus filter to apply
            ProductSortField field, // Field to sort results by
            SortDirection direction) throws Exception { // Sort direction

        System.out.println("\n--- Keyword: " + keyword // Prints test case header with keyword
            + " | " + status + " | " + field + " | " + direction + " ---"); // Appends filter and sort parameters

        List<Product> products = // [OOP: Polymorphism] Stores returned products via List interface
            service.searchFilterAndSortProducts( // Invokes combined search, filter, and sort service method
                keyword, status, field, direction // Passes query parameters
            );

        for (Product product : products) { // Validates each returned product against keyword and stock status
            boolean matchesKeyword = product.getProductName() // [OOP: Encapsulation] Gets product name via getter
                .toLowerCase() // Normalizes product name to lowercase
                .contains(keyword.toLowerCase()); // Checks case-insensitive substring match

            int quantity = product.getQuantity(); // [OOP: Encapsulation] Gets current stock quantity via getter
            int threshold = product.getLowStockThreshold(); // [OOP: Encapsulation] Gets low-stock threshold via getter

            boolean matchesStatus = switch (status) { // Checks whether quantity satisfies the requested StockStatus
                case IN_STOCK -> quantity > threshold; // IN_STOCK when quantity exceeds threshold
                case LOW_STOCK -> // LOW_STOCK when quantity is positive and at or below threshold
                    quantity > 0 && quantity <= threshold; // Evaluates low-stock range
                case OUT_OF_STOCK -> quantity == 0; // OUT_OF_STOCK when quantity is zero
            };

            if (!matchesKeyword || !matchesStatus) { // Fails if either keyword or stock status filter was violated
                throw new AssertionError( // Throws AssertionError for invalid search/filter result
                    "Search or stock filter returned an invalid product." // Error message
                );
            }

            System.out.printf( // Prints validated product details
                "ID: %d | Name: %s | Quantity: %d | Price: %d%n", // Format string
                product.getProductId(), // [OOP: Encapsulation] Reads product ID
                product.getProductName(), // [OOP: Encapsulation] Reads product name
                quantity, // Prints quantity
                product.getPriceCentavos() // [OOP: Encapsulation] Reads price in centavos
            );
        }

        for (int i = 1; i < products.size(); i++) { // Verifies pairwise sort ordering of the returned list
            Product previous = products.get(i - 1); // Gets previous product in list
            Product current = products.get(i); // Gets current product in list

            int comparison = switch (field) { // Compares adjacent products by the specified sort field
                case ID -> Integer.compare( // Compares IDs
                    previous.getProductId(), current.getProductId() // [OOP: Encapsulation] Reads IDs via getters
                );
                case NAME -> previous.getProductName().compareToIgnoreCase( // Compares names case-insensitively
                    current.getProductName() // [OOP: Encapsulation] Reads current product name via getter
                );
                case QUANTITY -> Integer.compare( // Compares quantities
                    previous.getQuantity(), current.getQuantity() // [OOP: Encapsulation] Reads quantities via getters
                );
                case PRICE -> Integer.compare( // Compares prices in centavos
                    previous.getPriceCentavos(), current.getPriceCentavos() // [OOP: Encapsulation] Reads prices via getters
                );
            };

            if (direction == SortDirection.DESCENDING) { // Checks for descending sort direction
                comparison = -comparison; // Flips comparison sign for descending order check
            }

            if (comparison > 0) { // Throws if adjacent items are out of order
                throw new AssertionError("Incorrect sorting order."); // Fails test on sort order violation
            }
        }

        System.out.println("Products found: " + products.size()); // Prints number of matching products
        System.out.println("Search, filter, and sort: PASSED"); // Confirms test case passed
    }
}
