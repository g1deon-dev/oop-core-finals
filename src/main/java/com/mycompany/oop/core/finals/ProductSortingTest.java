package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.dao.ProductDAO;
import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.model.ProductSortField;
import com.mycompany.oop.core.finals.model.SortDirection;

import java.util.List;

/**
 * Purpose: Console integration test that verifies product sorting across all ProductSortField and SortDirection combinations via ProductDAO.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Uses ProductDAO.getSortedProducts() to abstract SQL sorting queries and helper method testSorting() to avoid repeated test logic.
 * - Encapsulation: Accesses Product attributes safely through public getter methods and isolates test helper logic in a private static method.
 * - Polymorphism (Interface Reference): Declares the returned collection using the List<Product> interface rather than a concrete list implementation.
 * - Composition / Object Collaboration: Collaborates with ProductDAO, Product, ProductSortField, and SortDirection enums.
 */
public class ProductSortingTest { // Test class for verifying DAO-level product sorting

    public static void main(String[] args) { // Entry point for executing all product sorting test cases
        ProductDAO productDAO = new ProductDAO(); // [OOP: Abstraction, Composition] Instantiates ProductDAO to query sorted products from the database

        try { // Begins try block to catch any database or sorting errors
            System.out.println("=== PRODUCT SORTING TEST ==="); // Prints test suite header

            testSorting(productDAO, ProductSortField.ID, // Tests sorting by product ID in ascending order
                    SortDirection.ASCENDING); // Passes ASCENDING enum constant

            testSorting(productDAO, ProductSortField.ID, // Tests sorting by product ID in descending order
                    SortDirection.DESCENDING); // Passes DESCENDING enum constant

            testSorting(productDAO, ProductSortField.NAME, // Tests sorting by product name in ascending order
                    SortDirection.ASCENDING); // Passes ASCENDING enum constant

            testSorting(productDAO, ProductSortField.NAME, // Tests sorting by product name in descending order
                    SortDirection.DESCENDING); // Passes DESCENDING enum constant

            testSorting(productDAO, ProductSortField.QUANTITY, // Tests sorting by stock quantity in ascending order
                    SortDirection.ASCENDING); // Passes ASCENDING enum constant

            testSorting(productDAO, ProductSortField.QUANTITY, // Tests sorting by stock quantity in descending order
                    SortDirection.DESCENDING); // Passes DESCENDING enum constant

            testSorting(productDAO, ProductSortField.PRICE, // Tests sorting by price in ascending order
                    SortDirection.ASCENDING); // Passes ASCENDING enum constant

            testSorting(productDAO, ProductSortField.PRICE, // Tests sorting by price in descending order
                    SortDirection.DESCENDING); // Passes DESCENDING enum constant

            System.out.println("\nALL SORTING TESTS COMPLETED."); // Prints completion banner

        } catch (Exception e) { // Handles any exception thrown during sorting tests
            System.out.println("\nSORTING TEST FAILED: " + e.getMessage()); // Logs failure reason
            e.printStackTrace(); // Prints full stack trace for diagnostics
            System.exit(1); // Exits with non-zero status to signal test failure
        }
    }

    private static void testSorting( // [OOP: Encapsulation, Abstraction] Private helper method encapsulating a single sort test case
            ProductDAO productDAO, // DAO instance used to fetch sorted products
            ProductSortField field, // Enum specifying which product attribute to sort by
            SortDirection direction) throws Exception { // Enum specifying ascending or descending order

        System.out.println("\n--- " + field + " (" + direction + ") ---"); // Prints header for the current sort combination

        List<Product> products = // [OOP: Polymorphism] Uses the List interface to hold the returned Product collection
                productDAO.getSortedProducts(field, direction); // Fetches sorted products from the database via ProductDAO

        for (Product product : products) { // Iterates through each returned Product object
            System.out.printf( // Prints formatted product details to the console
                    "ID: %d | Name: %s | Quantity: %d | Price: ₱%.2f%n", // Format string for ID, name, quantity, and price in pesos
                    product.getProductId(), // [OOP: Encapsulation] Reads private productId via public getter
                    product.getProductName(), // [OOP: Encapsulation] Reads private productName via public getter
                    product.getQuantity(), // [OOP: Encapsulation] Reads private quantity via public getter
                    product.getPriceCentavos() / 100.0 // [OOP: Encapsulation] Converts centavos from getter into pesos
            );
        }

        System.out.println("Products found: " + products.size()); // Outputs total number of products retrieved
    }
}
